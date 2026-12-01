package com.swasthyapath.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiSpecialtyExplainRequest(
        @NotBlank(message = "Specialty slug is required")
        @Size(max = 120)
        String specialtySlug
) {}
