package com.communityhero.controller;

import com.communityhero.dto.GeminiAnalysisResponse;
import com.communityhero.service.GeminiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Direct endpoint for standalone Gemini AI analysis.
 * Useful for testing the AI pipeline independently of issue creation.
 */
@RestController
@RequestMapping("/api/gemini")
@RequiredArgsConstructor
public class GeminiController {

    private final GeminiService geminiService;

    /**
     * Analyze a civic issue description (and optional image) with Gemini AI.
     */
    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GeminiAnalysisResponse> analyze(
            @RequestPart("description") String description,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {
        byte[] imageBytes = null;
        String mimeType = null;

        if (image != null && !image.isEmpty()) {
            imageBytes = image.getBytes();
            mimeType = image.getContentType();
        }

        GeminiAnalysisResponse response = geminiService.analyzeIssue(description, imageBytes, mimeType);
        return ResponseEntity.ok(response);
    }

    /**
     * Simple text-only analysis endpoint (JSON body).
     */
    @PostMapping("/analyze-text")
    public ResponseEntity<GeminiAnalysisResponse> analyzeText(
            @RequestBody Map<String, String> body
    ) {
        String description = body.getOrDefault("description", "");
        GeminiAnalysisResponse response = geminiService.analyzeIssue(description, null, null);
        return ResponseEntity.ok(response);
    }
}
