package com.communityhero.controller;

import com.communityhero.dto.GemmaAnalysisResponse;
import com.communityhero.service.GemmaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Direct endpoint for standalone Gemma AI analysis.
 * Useful for testing the AI pipeline independently of issue creation.
 */
@RestController
@RequestMapping("/api/gemma")
@RequiredArgsConstructor
public class GemmaController {

    private final GemmaService gemmaService;

    /**
     * Analyze a civic issue description (and optional image) with Gemma AI.
     */
    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GemmaAnalysisResponse> analyze(
            @RequestPart("description") String description,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {
        byte[] imageBytes = null;
        String mimeType = null;

        if (image != null && !image.isEmpty()) {
            imageBytes = image.getBytes();
            mimeType = image.getContentType();
        }

        GemmaAnalysisResponse response = gemmaService.analyzeIssue(description, imageBytes, mimeType);
        return ResponseEntity.ok(response);
    }

    /**
     * Simple text-only analysis endpoint (JSON body).
     */
    @PostMapping("/analyze-text")
    public ResponseEntity<GemmaAnalysisResponse> analyzeText(
            @RequestBody Map<String, String> body
    ) {
        String description = body.getOrDefault("description", "");
        GemmaAnalysisResponse response = gemmaService.analyzeIssue(description, null, null);
        return ResponseEntity.ok(response);
    }
}
