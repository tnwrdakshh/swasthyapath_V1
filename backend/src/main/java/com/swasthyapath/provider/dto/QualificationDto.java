package com.swasthyapath.provider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QualificationDto(
    @NotBlank(message = "Degree is required")
    @Size(max = 120, message = "Degree must not exceed 120 characters")
    String degree,

    @NotBlank(message = "Institution is required")
    @Size(max = 200, message = "Institution must not exceed 200 characters")
    String institution,

    Integer completionYear
) {}
