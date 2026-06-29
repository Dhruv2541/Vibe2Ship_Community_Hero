package com.communityhero.dto;

import com.communityhero.model.IssueCategory;
import com.communityhero.model.IssueStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Outgoing response DTO for issue data.
 * Includes user-submitted fields and AI analysis results.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueResponse {

    private Long id;
    private String title;
    private String description;
    private IssueCategory category;
    private IssueStatus status;
    private Integer severity;
    private Double latitude;
    private Double longitude;
    private String address;
    private List<String> imageUrls;
    private Integer upvoteCount;

    // Gemini AI analysis
    private IssueCategory aiCategory;
    private Integer aiPriority;
    private String aiSummary;
    private String aiDepartment;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;

    /** Whether the current user (by fingerprint) has already upvoted */
    private Boolean hasUpvoted;
}
