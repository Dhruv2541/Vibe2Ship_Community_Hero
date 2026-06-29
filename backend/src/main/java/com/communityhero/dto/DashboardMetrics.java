package com.communityhero.dto;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * DTO for the impact dashboard aggregated metrics endpoint.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardMetrics {

    private Long totalIssues;
    private Long openIssues;
    private Long resolvedIssues;
    private Long inProgressIssues;
    private Long verifiedIssues;
    private Long totalUpvotes;

    /** Average resolution time in hours */
    private Double avgResolutionTimeHours;

    /** Issue counts grouped by category (e.g., {"POTHOLE": 12, "STREETLIGHT": 5}) */
    private Map<String, Long> issuesByCategory;

    /** Issue counts grouped by status */
    private Map<String, Long> issuesByStatus;

    /** Recent activity entries for the feed */
    private List<ActivityEntry> recentActivity;

    /** Monthly trend data for charts */
    private List<MonthlyTrend> monthlyTrends;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ActivityEntry {
        private Long issueId;
        private String title;
        private String action;    // "REPORTED", "UPVOTED", "RESOLVED"
        private String category;
        private String timestamp;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MonthlyTrend {
        private String month;      // "2026-01", "2026-02", etc.
        private Long reported;
        private Long resolved;
    }
}
