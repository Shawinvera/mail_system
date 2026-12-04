package com.mailflow.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateCoverLetterRequest(
        @NotBlank(message = "Job description is required")
        @Size(min = 50, max = 10000, message = "Job description must be between 50 and 10,000 characters")
        String jobDescription,

        @NotBlank(message = "Company name is required")
        @Size(max = 160)
        String company,

        @NotBlank(message = "Position title is required")
        @Size(max = 160)
        String position
) {}
