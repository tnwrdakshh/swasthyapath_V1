package com.swasthyapath.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiSearchAssistRequest(
        @NotBlank(message = "Search query is required")
        @Size(max = 500, message = "Query must not exceed 500 characters")
        String query,

        @Size(max = 100, message = "City must not exceed 100 characters")
        String city
) {}
