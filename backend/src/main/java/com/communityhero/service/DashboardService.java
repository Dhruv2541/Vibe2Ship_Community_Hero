package com.communityhero.service;

import com.communityhero.dto.DashboardMetrics;
import com.communityhero.model.Issue;
import com.communityhero.model.IssueStatus;
import com.communityhero.repository.IssueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service computing aggregated civic metrics for the impact dashboard.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DashboardService {

    private final IssueRepository issueRepository;

    /**
     * Computes all dashboard metrics in a single call.
     */
    public DashboardMetrics getMetrics() {
        List<Issue> allIssues = issueRepository.findAll();

        // Counts by status
        long total = allIssues.size();
        long open = allIssues.stream().filter(i -> i.getStatus() == IssueStatus.OPEN).count();
        long verified = allIssues.stream().filter(i -> i.getStatus() == IssueStatus.VERIFIED).count();
        long inProgress = allIssues.stream().filter(i -> i.getStatus() == IssueStatus.IN_PROGRESS).count();
        long resolved = allIssues.stream().filter(i -> i.getStatus() == IssueStatus.RESOLVED || i.getStatus() == IssueStatus.CLOSED).count();
        long totalUpvotes = allIssues.stream().mapToLong(Issue::getUpvoteCount).sum();

        // Average resolution time
        Double avgResolution = issueRepository.averageResolutionTimeHours();

        // Issues by category
        Map<String, Long> byCategory = allIssues.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getCategory().name(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        // Issues by status
        Map<String, Long> byStatus = allIssues.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getStatus().name(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        // Recent activity (last 20 issues)
        List<Issue> recent = issueRepository.findTop20ByOrderByCreatedAtDesc();
        List<DashboardMetrics.ActivityEntry> activityFeed = recent.stream()
                .map(issue -> DashboardMetrics.ActivityEntry.builder()
                        .issueId(issue.getId())
                        .title(issue.getTitle())
                        .action(issue.getStatus() == IssueStatus.RESOLVED ? "RESOLVED" : "REPORTED")
                        .category(issue.getCategory().name())
                        .timestamp(issue.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .build())
                .toList();

        // Monthly trends
        DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("yyyy-MM");
        Map<String, Long> reportedByMonth = allIssues.stream()
                .collect(Collectors.groupingBy(
                        i -> i.getCreatedAt().format(monthFormat),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        Map<String, Long> resolvedByMonth = allIssues.stream()
                .filter(i -> i.getResolvedAt() != null)
                .collect(Collectors.groupingBy(
                        i -> i.getResolvedAt().format(monthFormat),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        // Merge months
        List<DashboardMetrics.MonthlyTrend> trends = reportedByMonth.keySet().stream()
                .sorted()
                .map(month -> DashboardMetrics.MonthlyTrend.builder()
                        .month(month)
                        .reported(reportedByMonth.getOrDefault(month, 0L))
                        .resolved(resolvedByMonth.getOrDefault(month, 0L))
                        .build())
                .toList();

        return DashboardMetrics.builder()
                .totalIssues(total)
                .openIssues(open)
                .resolvedIssues(resolved)
                .inProgressIssues(inProgress)
                .verifiedIssues(verified)
                .totalUpvotes(totalUpvotes)
                .avgResolutionTimeHours(avgResolution != null ? avgResolution : 0.0)
                .issuesByCategory(byCategory)
                .issuesByStatus(byStatus)
                .recentActivity(activityFeed)
                .monthlyTrends(trends)
                .build();
    }
}
