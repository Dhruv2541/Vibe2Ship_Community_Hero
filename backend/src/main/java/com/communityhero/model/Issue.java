package com.communityhero.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Core domain entity representing a civic issue reported by a community member.
 * Stores user-submitted data alongside AI-generated analysis from Gemini.
 */
@Entity
@Table(name = "issues", indexes = {
    @Index(name = "idx_issue_category", columnList = "category"),
    @Index(name = "idx_issue_status", columnList = "status"),
    @Index(name = "idx_issue_location", columnList = "latitude, longitude"),
    @Index(name = "idx_issue_created", columnList = "createdAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IssueCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private IssueStatus status = IssueStatus.OPEN;

    /** User-reported severity: 1 (minor) to 5 (critical) */
    @Column(nullable = false)
    private Integer severity;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    /** Optional address string (reverse-geocoded or user-entered) */
    @Column(length = 500)
    private String address;

    /** Comma-separated list of image URLs stored in GCS */
    @Column(columnDefinition = "TEXT")
    private String imageUrls;

    @Column(nullable = false)
    @Builder.Default
    private Integer upvoteCount = 0;

    // ─── Gemini AI Analysis Fields ────────────────────────────────────

    /** AI-suggested category (may differ from user-selected) */
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private IssueCategory aiCategory;

    /** AI-assigned priority score: 1 (low) to 10 (critical) */
    private Integer aiPriority;

    /** AI-generated summary of the issue */
    @Column(columnDefinition = "TEXT")
    private String aiSummary;

    /** AI-recommended department for resolution */
    @Column(length = 200)
    private String aiDepartment;

    // ─── Relationships ────────────────────────────────────────────────

    @OneToMany(mappedBy = "issue", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Vote> votes = new ArrayList<>();

    // ─── Timestamps ───────────────────────────────────────────────────

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private LocalDateTime resolvedAt;

    // ─── Helpers ──────────────────────────────────────────────────────

    /** Returns image URLs as a list, splitting the comma-separated string. */
    public List<String> getImageUrlList() {
        if (imageUrls == null || imageUrls.isBlank()) {
            return List.of();
        }
        return List.of(imageUrls.split(","));
    }

    /** Sets image URLs from a list, joining into a comma-separated string. */
    public void setImageUrlList(List<String> urls) {
        this.imageUrls = urls == null ? null : String.join(",", urls);
    }
}
