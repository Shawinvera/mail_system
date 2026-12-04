package com.mailflow.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCoverLetterRequest(
        @NotBlank(message = "Content is required")
        @Size(max = 20000)
        String content
) {}
