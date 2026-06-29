package com.communityhero.repository;

import com.communityhero.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA repository for Vote entities.
 */
@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {

    /** Check if a fingerprint has already voted on a specific issue */
    boolean existsByIssueIdAndVoterFingerprint(Long issueId, String voterFingerprint);

    /** Find a specific vote by issue and fingerprint */
    Optional<Vote> findByIssueIdAndVoterFingerprint(Long issueId, String voterFingerprint);

    /** Count total votes for an issue */
    long countByIssueId(Long issueId);
}
