package com.communityhero.controller;

import com.communityhero.dto.IssueRequest;
import com.communityhero.dto.IssueResponse;
import com.communityhero.model.IssueCategory;
import com.communityhero.model.IssueStatus;
import com.communityhero.service.IssueService;
import com.communityhero.service.GeminiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * REST controller for civic issue CRUD operations.
 * Accepts multipart/form-data for image uploads.
 */
@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
@Slf4j
public class IssueController {

    private final IssueService issueService;
    private final GeminiService geminiService;

    /**
     * Create a new civic issue with optional image attachments.
     *
     * @param issue  JSON part containing issue details
     * @param images Optional image files (multipart)
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<IssueResponse> createIssue(
            @RequestPart("issue") @Valid IssueRequest issue,
            @RequestPart(value = "images", required = false) MultipartFile[] images
    ) {
        IssueResponse response = issueService.createIssue(issue, images);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * List all issues with optional filtering.
     */
    @GetMapping
    public ResponseEntity<List<IssueResponse>> getAllIssues(
            @RequestParam(required = false) IssueCategory category,
            @RequestParam(required = false) IssueStatus status
    ) {
        return ResponseEntity.ok(issueService.getAllIssues(category, status));
    }

    /**
     * Get issues within a geographic bounding box (for map viewport).
     */
    @GetMapping("/bounds")
    public ResponseEntity<List<IssueResponse>> getIssuesInBounds(
            @RequestParam double southLat,
            @RequestParam double northLat,
            @RequestParam double westLng,
            @RequestParam double eastLng
    ) {
        return ResponseEntity.ok(issueService.getIssuesInBounds(southLat, northLat, westLng, eastLng));
    }

    /**
     * Get a single issue by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<IssueResponse> getIssueById(
            @PathVariable Long id,
            @RequestHeader(value = "X-Voter-Fingerprint", required = false) String fingerprint
    ) {
        return ResponseEntity.ok(issueService.getIssueById(id, fingerprint));
    }

    /**
     * Upvote/verify an issue. Uses a browser fingerprint to prevent duplicates.
     */
    @PostMapping("/{id}/upvote")
    public ResponseEntity<IssueResponse> upvoteIssue(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        String fingerprint = body.getOrDefault("fingerprint", "anonymous");
        return ResponseEntity.ok(issueService.upvoteIssue(id, fingerprint));
    }

    /**
     * Update the status of an issue (e.g., OPEN → IN_PROGRESS → RESOLVED).
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<IssueResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        IssueStatus newStatus = IssueStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(issueService.updateStatus(id, newStatus));
    }

    /**
     * Triages/analyzes a citizen issue report image and returns raw JSON.
     */
    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> analyzeReport(@RequestParam("image") MultipartFile image) {
        try {
            log.info("Received issue analysis request for image: {}, size: {} bytes",
                    image.getOriginalFilename(), image.getSize());
            String jsonResult = geminiService.analyzeIssueRaw(image.getBytes(), image.getContentType());
            return ResponseEntity.ok(jsonResult);
        } catch (Exception e) {
            log.error("Failed to analyze image", e);
            return ResponseEntity.internalServerError().body("{\"error\": \"Failed to analyze image.\"}");
        }
    }
}
