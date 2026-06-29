package com.communityhero.config;

import com.google.genai.Client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for the Google Gemini AI SDK.
 * Creates a singleton Client bean configured with the API key.
 *
 * The API key is read from the GEMINI_API_KEY environment variable
 * (never hardcoded). The model name is configurable via application.yml.
 */
@Configuration
public class GeminiConfig {

    @Value("${gemini.api-key:${gemini.api.key:#{null}}}")
    private String apiKey;

    @Value("${gemini.model:gemini-2.0-flash}")
    private String modelName;

    /**
     * Creates the Gemini SDK Client bean.
     * Returns null if no API key is configured (allows app to start without Gemini).
     */
    @Bean
    public Client geminiClient() {
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("⚠️  GEMINI_API_KEY not set — Gemini AI features will be disabled.");
            return null;
        }
        return Client.builder()
                .apiKey(apiKey)
                .build();
    }

    @Bean
    public String geminiModelName() {
        return modelName;
    }
}
