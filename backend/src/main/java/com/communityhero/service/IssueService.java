package com.communityhero.service;

import com.communityhero.dto.GeminiAnalysisResponse;
import com.communityhero.dto.IssueRequest;
import com.communityhero.dto.IssueResponse;
import com.communityhero.model.Issue;
import com.communityhero.model.IssueCategory;
import com.communityhero.model.IssueStatus;
import com.communityhero.model.Vote;
import com.communityhero.repository.IssueRepository;
import com.communityhero.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Core business logic for civic issue management.
 * Orchestrates issue creation, file uploads, AI analysis, and community verification.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class IssueService {

    private final IssueRepository issueRepository;
    private final VoteRepository voteRepository;
    private final FileStorageService fileStorageService;
    private final GeminiService geminiService;

    /**
     * Creates a new civic issue with optional image uploads and AI analysis.
     *
     * Flow:
     * 1. Persist the Issue entity to get an ID
     * 2. Upload images to GCS using the issue ID as folder prefix
     * 3. Send description + first image to Gemini for analysis
     * 4. Enrich the issue with AI results and image URLs
     * 5. Save and return the full response
     */
    @Transactional
    public IssueResponse createIssue(IssueRequest request, MultipartFile[] images) {
        // 1. Build and save the issue to get an ID
        Issue issue = Issue.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .severity(request.getSeverity())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .address(request.getAddress())
                .status(IssueStatus.OPEN)
                .upvoteCount(0)
                .build();

        issue = issueRepository.save(issue);
        log.info("Created issue #{}: {}", issue.getId(), issue.getTitle());

        // 2. Upload images to GCS
        if (images != null && images.length > 0) {
            List<String> imageUrls = fileStorageService.uploadFiles(images, issue.getId());
            issue.setImageUrlList(imageUrls);
            log.info("Uploaded {} images for issue #{}", imageUrls.size(), issue.getId());
        }

        // 3. Analyze with Gemini AI (async-safe: uses first image if available)
        byte[] imageBytes = null;
        String mimeType = null;
        if (images != null && images.length > 0 && !images[0].isEmpty()) {
            try {
                imageBytes = images[0].getBytes();
                mimeType = images[0].getContentType();
            } catch (IOException e) {
                log.warn("Could not read image bytes for Gemini analysis", e);
            }
        }

        GeminiAnalysisResponse analysis = geminiService.analyzeIssue(
                request.getDescription(), imageBytes, mimeType
        );

        // 4. Enrich issue with AI results
        issue.setAiCategory(analysis.getSuggestedCategory());
        issue.setAiPriority(analysis.getPriorityScore());
        issue.setAiSummary(analysis.getSummary());
        issue.setAiDepartment(analysis.getRecommendedDepartment());

        issue = issueRepository.save(issue);
        log.info("Issue #{} enriched with Gemini analysis (priority: {}, dept: {})",
                issue.getId(), analysis.getPriorityScore(), analysis.getRecommendedDepartment());

        return mapToResponse(issue, null);
    }

    /**
     * Returns all issues, optionally filtered by category and/or status.
     */
    public List<IssueResponse> getAllIssues(IssueCategory category, IssueStatus status) {
        List<Issue> issues;
        if (category != null && status != null) {
            issues = issueRepository.findByCategoryAndStatus(category, status);
        } else if (category != null) {
            issues = issueRepository.findByCategory(category);
        } else if (status != null) {
            issues = issueRepository.findByStatus(status);
        } else {
            issues = issueRepository.findAll();
        }
        return issues.stream().map(i -> mapToResponse(i, null)).toList();
    }

    /**
     * Returns issues within a geographic bounding box.
     */
    public List<IssueResponse> getIssuesInBounds(
            double southLat, double northLat, double westLng, double eastLng
    ) {
        return issueRepository.findWithinBounds(southLat, northLat, westLng, eastLng)
                .stream()
                .map(i -> mapToResponse(i, null))
                .toList();
    }

    /**
     * Returns a single issue by ID.
     */
    public IssueResponse getIssueById(Long id, String fingerprint) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + id));
        return mapToResponse(issue, fingerprint);
    }

    /**
     * Registers an upvote for an issue. Prevents duplicates via fingerprint.
     */
    @Transactional
    public IssueResponse upvoteIssue(Long issueId, String voterFingerprint) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + issueId));

        // Check for duplicate vote
        if (voteRepository.existsByIssueIdAndVoterFingerprint(issueId, voterFingerprint)) {
            log.info("Duplicate upvote attempt for issue #{} by {}", issueId, voterFingerprint);
            return mapToResponse(issue, voterFingerprint);
        }

        // Record the vote
        Vote vote = Vote.builder()
                .issue(issue)
                .voterFingerprint(voterFingerprint)
                .build();
        voteRepository.save(vote);

        // Increment count
        issue.setUpvoteCount(issue.getUpvoteCount() + 1);

        // Auto-verify if threshold reached (5+ upvotes)
        if (issue.getUpvoteCount() >= 5 && issue.getStatus() == IssueStatus.OPEN) {
            issue.setStatus(IssueStatus.VERIFIED);
            log.info("Issue #{} auto-verified with {} upvotes", issueId, issue.getUpvoteCount());
        }

        issue = issueRepository.save(issue);
        return mapToResponse(issue, voterFingerprint);
    }

    /**
     * Updates the status of an issue.
     */
    @Transactional
    public IssueResponse updateStatus(Long issueId, IssueStatus newStatus) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + issueId));

        issue.setStatus(newStatus);
        if (newStatus == IssueStatus.RESOLVED) {
            issue.setResolvedAt(LocalDateTime.now());
        }

        issue = issueRepository.save(issue);
        log.info("Issue #{} status updated to {}", issueId, newStatus);
        return mapToResponse(issue, null);
    }

    /**
     * Maps an Issue entity to the response DTO.
     */
    private IssueResponse mapToResponse(Issue issue, String fingerprint) {
        Boolean hasUpvoted = null;
        if (fingerprint != null) {
            hasUpvoted = voteRepository.existsByIssueIdAndVoterFingerprint(issue.getId(), fingerprint);
        }

        return IssueResponse.builder()
                .id(issue.getId())
                .title(issue.getTitle())
                .description(issue.getDescription())
                .category(issue.getCategory())
                .status(issue.getStatus())
                .severity(issue.getSeverity())
                .latitude(issue.getLatitude())
                .longitude(issue.getLongitude())
                .address(issue.getAddress())
                .imageUrls(issue.getImageUrlList())
                .upvoteCount(issue.getUpvoteCount())
                .aiCategory(issue.getAiCategory())
                .aiPriority(issue.getAiPriority())
                .aiSummary(issue.getAiSummary())
                .aiDepartment(issue.getAiDepartment())
                .createdAt(issue.getCreatedAt())
                .updatedAt(issue.getUpdatedAt())
                .resolvedAt(issue.getResolvedAt())
                .hasUpvoted(hasUpvoted)
                .build();
    }
}
