package com.communityhero.service;

import com.communityhero.dto.GemmaAnalysisResponse;
import com.communityhero.model.IssueCategory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

/**
 * Service calling NVIDIA integrate API for civic issue analysis.
 * Uses google/diffusiongemma-26b-a4b-it (multimodal) by default.
 *
 * Sends issue text + optional image to NVIDIA and requests a structured JSON
 * response containing: suggested category, priority score, summary, and
 * recommended municipal department.
 */
@Service
@Slf4j
public class GemmaService {

    private final String apiKey;
    private final String baseUrl;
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

    public GemmaService(
            @Value("${nvidia.api-key:}") String apiKey,
            @Value("${nvidia.base-url:https://integrate.api.nvidia.com/v1}") String baseUrl,
            @Value("${nvidia.model:google/diffusiongemma-26b-a4b-it}") String modelName,
            ObjectMapper objectMapper
    ) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.modelName = modelName;
        this.objectMapper = objectMapper;
    }

    /**
     * Analyzes a civic issue using NVIDIA AI.
     *
     * @param description Text description of the issue
     * @param imageBytes  Optional image bytes (JPEG/PNG) for multimodal analysis
     * @param mimeType    MIME type of the image (e.g., "image/jpeg")
     * @return Structured analysis response, or a fallback if API is unavailable
     */
    public GemmaAnalysisResponse analyzeIssue(String description, @Nullable byte[] imageBytes, @Nullable String mimeType) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("NVIDIA API key not configured — returning fallback analysis");
            return buildFallbackResponse(description);
        }

        try {
            String rawJson = executeNvidiaRequest(description, imageBytes, mimeType);
            log.info("NVIDIA API raw response: {}", rawJson);
            return parseGemmaResponse(rawJson);
        } catch (Exception e) {
            log.error("NVIDIA API call failed — returning fallback analysis", e);
            return buildFallbackResponse(description);
        }
    }

    /**
     * Helper to execute request with base64 image (if provided) and handle fallback.
     */
    private String executeNvidiaRequest(String description, @Nullable byte[] imageBytes, @Nullable String mimeType) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("model", this.modelName);

        List<Map<String, Object>> messages = new ArrayList<>();

        // System message
        Map<String, Object> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", SYSTEM_INSTRUCTION);
        messages.add(systemMessage);

        // User message
        Map<String, Object> userMessage = new HashMap<>();
        userMessage.put("role", "user");

        if (imageBytes != null && imageBytes.length > 0 && mimeType != null) {
            List<Map<String, Object>> contentList = new ArrayList<>();
            
            Map<String, Object> textPart = new HashMap<>();
            textPart.put("type", "text");
            textPart.put("text", "Analyze this civic issue report: " + description);
            contentList.add(textPart);

            Map<String, Object> imagePart = new HashMap<>();
            imagePart.put("type", "image_url");
            Map<String, String> imageUrlMap = new HashMap<>();
            imageUrlMap.put("url", "data:" + mimeType + ";base64," + Base64.getEncoder().encodeToString(imageBytes));
            imagePart.put("image_url", imageUrlMap);
            contentList.add(imagePart);

            userMessage.put("content", contentList);
        } else {
            userMessage.put("content", "Analyze this civic issue report: " + description);
        }
        messages.add(userMessage);

        payload.put("messages", messages);
        payload.put("temperature", 0.1); // lower temperature for more stable JSON output
        payload.put("top_p", 0.95);
        payload.put("max_tokens", 4096);

        Map<String, Object> extraBody = new HashMap<>();
        Map<String, Object> chatTemplateKwargs = new HashMap<>();
        chatTemplateKwargs.put("enable_thinking", true);
        extraBody.put("chat_template_kwargs", chatTemplateKwargs);
        payload.put("extra_body", extraBody);
        payload.put("stream", false);

        String jsonPayload = objectMapper.writeValueAsString(payload);

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(this.baseUrl + "/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + this.apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        log.info("Sending request to NVIDIA API (BaseURL: {}, Model: {})", this.baseUrl, this.modelName);
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            log.error("NVIDIA API returned error status {}: {}", response.statusCode(), response.body());
            throw new RuntimeException("API error status code: " + response.statusCode() + ", body: " + response.body());
        }

        JsonNode rootNode = objectMapper.readTree(response.body());
        JsonNode choices = rootNode.path("choices");
        if (choices.isArray() && !choices.isEmpty()) {
            return choices.get(0).path("message").path("content").asText();
        }

        throw new RuntimeException("Unexpected response format: " + response.body());
    }

    /**
     * Parses the JSON response string into a DTO.
     */
    private GemmaAnalysisResponse parseGemmaResponse(String responseText) {
        try {
            // Robust JSON extraction (looks for the first { and last })
            String cleaned = responseText.trim();
            int firstBrace = cleaned.indexOf("{");
            int lastBrace = cleaned.lastIndexOf("}");
            if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
                cleaned = cleaned.substring(firstBrace, lastBrace + 1);
            }

            JsonNode json = objectMapper.readTree(cleaned);

            return GemmaAnalysisResponse.builder()
                    .suggestedCategory(parseCategory(json.path("issue_category").asText("OTHER")))
                    .priorityScore(json.path("hazard_score").asInt(5))
                    .summary(json.path("detailed_description").asText("AI analysis pending."))
                    .recommendedDepartment(json.path("recommended_department").asText("General Services"))
                    .confidence(0.9)
                    .build();

        } catch (Exception e) {
            log.error("Failed to parse AI response: {}", responseText, e);
            return GemmaAnalysisResponse.builder()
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
     * Analyzes a report using NVIDIA AI and returns the raw JSON string.
     */
    public String analyzeIssueRaw(@Nullable byte[] imageBytes, @Nullable String mimeType) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("NVIDIA API key not configured — returning empty JSON");
            return "{}";
        }

        try {
            return executeNvidiaRequest("Analyze this citizen report. Return the requested JSON object.", imageBytes, mimeType);
        } catch (Exception e) {
            log.error("NVIDIA API call failed", e);
            return "{\"error\": \"Failed to analyze image.\"}";
        }
    }

    /**
     * Returns a sensible default when API is unavailable.
     */
    private GemmaAnalysisResponse buildFallbackResponse(String description) {
        return GemmaAnalysisResponse.builder()
                .suggestedCategory(IssueCategory.OTHER)
                .priorityScore(5)
                .summary("AI analysis unavailable — issue queued for manual review. Description: "
                         + (description.length() > 100 ? description.substring(0, 100) + "..." : description))
                .recommendedDepartment("General Services")
                .confidence(0.0)
                .build();
    }
}
