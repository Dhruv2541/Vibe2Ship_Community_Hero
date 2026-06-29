package com.communityhero.repository;

import com.communityhero.model.Issue;
import com.communityhero.model.IssueCategory;
import com.communityhero.model.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for Issue entities.
 * Provides standard CRUD plus custom queries for dashboard analytics.
 */
@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByCategory(IssueCategory category);

    List<Issue> findByStatus(IssueStatus status);

    List<Issue> findByCategoryAndStatus(IssueCategory category, IssueStatus status);

    long countByStatus(IssueStatus status);

    long countByCategory(IssueCategory category);

    /** Find issues within a geographic bounding box */
    @Query("SELECT i FROM Issue i WHERE i.latitude BETWEEN :southLat AND :northLat " +
           "AND i.longitude BETWEEN :westLng AND :eastLng")
    List<Issue> findWithinBounds(
        @Param("southLat") double southLat,
        @Param("northLat") double northLat,
        @Param("westLng") double westLng,
        @Param("eastLng") double eastLng
    );

    /** Get the most recent issues ordered by creation date */
    List<Issue> findTop20ByOrderByCreatedAtDesc();

    /** Sum all upvotes across all issues */
    @Query("SELECT COALESCE(SUM(i.upvoteCount), 0) FROM Issue i")
    long sumUpvoteCount();

    /** Average resolution time in hours for resolved issues */
    @Query("SELECT AVG(TIMESTAMPDIFF(HOUR, i.createdAt, i.resolvedAt)) FROM Issue i WHERE i.resolvedAt IS NOT NULL")
    Double averageResolutionTimeHours();
}
