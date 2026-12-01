package com.swasthyapath.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiPlatformHelpRequest(
        @NotBlank(message = "Question is required")
        @Size(max = 500)
        String question
) {}
