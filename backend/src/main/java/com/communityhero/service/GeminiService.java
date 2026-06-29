package com.communityhero.service;

import com.communityhero.dto.GeminiAnalysisResponse;
import com.communityhero.model.IssueCategory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Service wrapping the com.google.genai Java SDK for civic issue analysis.
 *
 * Sends issue text + optional image to Gemini and requests a structured JSON
 * response containing: suggested category, priority score, summary, and
 * recommended municipal department.
 */
@Service
@Slf4j
public class GeminiService {

    private final Client geminiClient;
    private final String modelName;
    private final ObjectMapper objectMapper;

    private static final String SYSTEM_INSTRUCTION = """
        You are an expert Civic Infrastructure Triaging AI. Your objective is to analyze image and video-based issue reporting from citizens. You will evaluate the visual evidence, identify the primary problem, assess the potential hazard level, and categorize the issue. You must only respond in valid JSON format. Do not include any conversational text, markdown formatting outside of the JSON block, or pleasantries.

        {
          "issue_category": "Pothole | Water Leakage | Streetlight | Waste Management | General Infrastructure",
          "severity_level": "Low | Medium | High | Critical",
          "hazard_score": "Integer between 1 and 10",
          "ai_generated_title": "Short, 4-5 word summary of the issue",
          "detailed_description": "A 2-sentence description of the visual damage and potential impact",
          "recommended_department": "Roads & Bridges | Water & Sanitation | Electricity | Solid Waste",
          "immediate_action_required": "Boolean (true/false)"
        }
        """;

    public GeminiService(
            @Nullable Client geminiClient,
            @Qualifier("geminiModelName") String modelName,
            ObjectMapper objectMapper
    ) {
        this.geminiClient = geminiClient;
        this.modelName = modelName;
        this.objectMapper = objectMapper;
    }

    /**
     * Analyzes a civic issue using Gemini AI.
     *
     * @param description Text description of the issue
     * @param imageBytes  Optional image bytes (JPEG/PNG) for multimodal analysis
     * @param mimeType    MIME type of the image (e.g., "image/jpeg")
     * @return Structured analysis response, or a fallback if Gemini is unavailable
     */
    public GeminiAnalysisResponse analyzeIssue(String description, @Nullable byte[] imageBytes, @Nullable String mimeType) {
        if (geminiClient == null) {
            log.warn("Gemini client not configured — returning fallback analysis");
            return buildFallbackResponse(description);
        }

        try {
            // Build the content parts
            List<Part> parts = new ArrayList<>();

            // Add text part
            parts.add(Part.fromText("Analyze this civic issue report:\n\n" + description));

            // Add image part if provided (multimodal)
            if (imageBytes != null && imageBytes.length > 0 && mimeType != null) {
                Blob imageBlob = Blob.builder()
                        .mimeType(mimeType)
                        .data(imageBytes)
                        .build();
                parts.add(Part.builder().inlineData(imageBlob).build());
                log.info("Sending multimodal request to Gemini (text + image, {} bytes)", imageBytes.length);
            } else {
                log.info("Sending text-only request to Gemini");
            }

            // Build generation config
            GenerateContentConfig config = GenerateContentConfig.builder()
                    .systemInstruction(Content.fromParts(Part.fromText(SYSTEM_INSTRUCTION)))
                    .temperature(0.1f)
                    .maxOutputTokens(8192)
                    .build();

            // Call Gemini
            GenerateContentResponse response = geminiClient.models.generateContent(
                    modelName,
                    Content.fromParts(parts.toArray(new Part[0])),
                    config
            );

            String responseText = response.text();
            log.info("Gemini raw response: {}", responseText);

            return parseGeminiResponse(responseText);

        } catch (Exception e) {
            log.error("Gemini API call failed — returning fallback analysis", e);
            return buildFallbackResponse(description);
        }
    }

    /**
     * Parses the JSON response string from Gemini into a DTO.
     */
    private GeminiAnalysisResponse parseGeminiResponse(String responseText) {
        try {
            // Clean response (remove markdown code block wrappers if present)
            String cleaned = responseText.trim();
            if (cleaned.startsWith("```json")) {
                cleaned = cleaned.substring(7);
            }
            if (cleaned.startsWith("```")) {
                cleaned = cleaned.substring(3);
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.length() - 3);
            }
            cleaned = cleaned.trim();

            JsonNode json = objectMapper.readTree(cleaned);

            return GeminiAnalysisResponse.builder()
                    .suggestedCategory(parseCategory(json.path("issue_category").asText("OTHER")))
                    .priorityScore(json.path("hazard_score").asInt(5))
                    .summary(json.path("detailed_description").asText("AI analysis pending."))
                    .recommendedDepartment(json.path("recommended_department").asText("General Services"))
                    .confidence(0.9)
                    .build();

        } catch (Exception e) {
            log.error("Failed to parse Gemini response: {}", responseText, e);
            return GeminiAnalysisResponse.builder()
                    .suggestedCategory(IssueCategory.OTHER)
                    .priorityScore(5)
                    .summary("AI analysis could not be parsed.")
                    .recommendedDepartment("General Services")
                    .confidence(0.0)
                    .build();
        }
    }

    /**
     * Safely parses a category string into the enum, defaulting to OTHER.
     */
    private IssueCategory parseCategory(String category) {
        if (category == null) return IssueCategory.OTHER;
        String normalized = category.toLowerCase().trim();
        if (normalized.contains("pothole")) return IssueCategory.POTHOLE;
        if (normalized.contains("water") || normalized.contains("leak")) return IssueCategory.WATER_LEAK;
        if (normalized.contains("streetlight")) return IssueCategory.STREETLIGHT;
        if (normalized.contains("waste") || normalized.contains("dumping") || normalized.contains("solid")) return IssueCategory.ILLEGAL_DUMPING;
        if (normalized.contains("infrastructure") || normalized.contains("road") || normalized.contains("damage") || normalized.contains("bridges")) return IssueCategory.ROAD_DAMAGE;
        
        try {
            return IssueCategory.valueOf(category.toUpperCase().trim().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            return IssueCategory.OTHER;
        }
    }

    /**
     * Analyzes a report using Gemini AI and returns the raw JSON string.
     */
    public String analyzeIssueRaw(@Nullable byte[] imageBytes, @Nullable String mimeType) {
        if (geminiClient == null) {
            log.warn("Gemini client not configured — returning empty JSON");
            return "{}";
        }

        try {
            List<Part> parts = new ArrayList<>();
            parts.add(Part.fromText("Analyze this citizen report. Return the requested JSON object."));

            if (imageBytes != null && imageBytes.length > 0 && mimeType != null) {
                Blob imageBlob = Blob.builder()
                        .mimeType(mimeType)
                        .data(imageBytes)
                        .build();
                parts.add(Part.builder().inlineData(imageBlob).build());
            }

            GenerateContentConfig config = GenerateContentConfig.builder()
                    .systemInstruction(Content.fromParts(Part.fromText(SYSTEM_INSTRUCTION)))
                    .temperature(0.1f)
                    .maxOutputTokens(8192)
                    .build();

            GenerateContentResponse response = geminiClient.models.generateContent(
                    modelName,
                    Content.fromParts(parts.toArray(new Part[0])),
                    config
            );

            return response.text();
        } catch (Exception e) {
            log.error("Gemini API call failed", e);
            return "{\"error\": \"Failed to analyze image.\"}";
        }
    }

    /**
     * Returns a sensible default when Gemini is unavailable.
     */
    private GeminiAnalysisResponse buildFallbackResponse(String description) {
        return GeminiAnalysisResponse.builder()
                .suggestedCategory(IssueCategory.OTHER)
                .priorityScore(5)
                .summary("AI analysis unavailable — issue queued for manual review. Description: "
                         + (description.length() > 100 ? description.substring(0, 100) + "..." : description))
                .recommendedDepartment("General Services")
                .confidence(0.0)
                .build();
    }
}
