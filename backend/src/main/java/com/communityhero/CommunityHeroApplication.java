package com.communityhero;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Community Hero — Hyperlocal Problem Solver
 *
 * Entry point for the Spring Boot REST API.
 * Provides civic issue reporting, community verification,
 * and AI-powered analysis via Google Gemini.
 */
@SpringBootApplication
public class CommunityHeroApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommunityHeroApplication.class, args);
    }
}
