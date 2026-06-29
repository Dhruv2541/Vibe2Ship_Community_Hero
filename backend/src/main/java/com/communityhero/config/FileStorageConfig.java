package com.communityhero.config;

import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Google Cloud Storage.
 * The GCS bucket is used to persist uploaded issue images
 * (Cloud Run containers are ephemeral — local filesystem is not viable).
 */
@Configuration
public class FileStorageConfig {

    @Value("${gcs.bucket-name:community-hero-uploads}")
    private String bucketName;

    @Value("${gcs.project-id:#{null}}")
    private String projectId;

    /**
     * Creates a GCS Storage client.
     * On Cloud Run, this auto-authenticates via the service account.
     * Locally, use GOOGLE_APPLICATION_CREDENTIALS env var or gcloud auth.
     */
    @Bean
    public Storage googleCloudStorage() {
        StorageOptions.Builder builder = StorageOptions.newBuilder();
        if (projectId != null && !projectId.isBlank()) {
            builder.setProjectId(projectId);
        }
        return builder.build().getService();
    }

    @Bean
    public String gcsBucketName() {
        return bucketName;
    }
}
