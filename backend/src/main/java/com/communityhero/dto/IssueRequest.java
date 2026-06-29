package com.communityhero.dto;

import com.communityhero.model.IssueCategory;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Incoming request DTO for creating a new civic issue.
 * Sent as the JSON part of a multipart/form-data request.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must be under 200 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must be under 5000 characters")
    private String description;

    @NotNull(message = "Category is required")
    private IssueCategory category;

    @NotNull(message = "Severity is required")
    @Min(value = 1, message = "Severity must be between 1 and 5")
    @Max(value = 5, message = "Severity must be between 1 and 5")
    private Integer severity;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
    private Double longitude;

    private String address;
}
