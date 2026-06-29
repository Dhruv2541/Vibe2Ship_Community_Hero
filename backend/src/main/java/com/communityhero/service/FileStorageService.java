package com.communityhero.service;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Cloud-based file storage service using Google Cloud Storage (GCS).
 *
 * Cloud Run instances are stateless and ephemeral — storing files on the
 * local filesystem would result in data loss when containers scale down.
 * This service uploads directly to a GCS bucket and returns public URLs.
 */
@Service
@Slf4j
public class FileStorageService {

    private final Storage storage;
    private final String bucketName;

    public FileStorageService(
            Storage storage,
            @Qualifier("gcsBucketName") String bucketName
    ) {
        this.storage = storage;
        this.bucketName = bucketName;
    }

    /**
     * Uploads multiple files to GCS under the given issue path.
     *
     * @param files   Array of multipart files to upload
     * @param issueId Logical grouping folder in the bucket
     * @return List of public GCS URLs for the uploaded files
     */
    public List<String> uploadFiles(MultipartFile[] files, Long issueId) {
        List<String> urls = new ArrayList<>();

        if (files == null || files.length == 0) {
            return urls;
        }

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;

            try {
                String objectName = buildObjectName(issueId, file.getOriginalFilename());
                BlobId blobId = BlobId.of(bucketName, objectName);
                BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                        .setContentType(file.getContentType())
                        .build();

                storage.create(blobInfo, file.getBytes());

                // Public URL format for GCS
                String publicUrl = String.format(
                    "https://storage.googleapis.com/%s/%s",
                    bucketName, objectName
                );
                urls.add(publicUrl);

                log.info("Uploaded file to GCS: {}", publicUrl);
            } catch (Exception e) {
                log.warn("GCS upload failed (credentials may not be configured). Falling back to local storage. Error: {}", e.getMessage());
                try {
                    java.nio.file.Path uploadPath = java.nio.file.Paths.get("uploads").toAbsolutePath();
                    if (!java.nio.file.Files.exists(uploadPath)) {
                        java.nio.file.Files.createDirectories(uploadPath);
                    }
                    String filename = UUID.randomUUID().toString() + "-" + file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
                    java.nio.file.Path target = uploadPath.resolve(filename);
                    java.nio.file.Files.write(target, file.getBytes());

                    String publicUrl = "http://localhost:8081/uploads/" + filename;
                    urls.add(publicUrl);
                    log.info("Saved file locally (fallback): {}", publicUrl);
                } catch (IOException ioException) {
                    log.error("Failed to save file locally during fallback", ioException);
                    throw new RuntimeException("Failed to upload or store file: " + file.getOriginalFilename(), ioException);
                }
            }
        }

        return urls;
    }

    /**
     * Uploads a single file and returns its public URL.
     */
    public String uploadFile(MultipartFile file, Long issueId) {
        List<String> urls = uploadFiles(new MultipartFile[]{file}, issueId);
        return urls.isEmpty() ? null : urls.get(0);
    }

    /**
     * Builds a unique object name to prevent collisions.
     * Format: issues/{issueId}/{uuid}-{originalFilename}
     */
    private String buildObjectName(Long issueId, String originalFilename) {
        String safeName = (originalFilename != null)
                ? originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_")
                : "upload";
        return String.format("issues/%d/%s-%s", issueId, UUID.randomUUID().toString().substring(0, 8), safeName);
    }

    /**
     * Deletes a file from GCS by its full URL.
     */
    public void deleteFile(String fileUrl) {
        try {
            String objectName = fileUrl.replace(
                String.format("https://storage.googleapis.com/%s/", bucketName), ""
            );
            storage.delete(BlobId.of(bucketName, objectName));
            log.info("Deleted file from GCS: {}", objectName);
        } catch (Exception e) {
            log.warn("Failed to delete file from GCS: {}", fileUrl, e);
        }
    }
}
