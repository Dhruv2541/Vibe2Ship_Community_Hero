package com.communityhero.dto;

import com.communityhero.model.IssueCategory;
import lombok.*;

/**
 * DTO representing the structured JSON response from Gemini AI
 * after analyzing a civic issue report (text + optional image).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GeminiAnalysisResponse {

    /** AI-suggested category based on description and image analysis */
    private IssueCategory suggestedCategory;

    /** Priority score from 1 (low) to 10 (critical) */
    private Integer priorityScore;

    /** Brief AI-generated summary of the issue */
    private String summary;

    /** Recommended municipal department for handling the issue */
    private String recommendedDepartment;

    /** Confidence level of the analysis (0.0 to 1.0) */
    private Double confidence;
}
