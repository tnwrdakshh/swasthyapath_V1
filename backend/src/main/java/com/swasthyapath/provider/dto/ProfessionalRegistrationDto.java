package com.swasthyapath.provider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProfessionalRegistrationDto(
    @NotBlank(message = "Registration number is required")
    @Size(max = 100, message = "Registration number must not exceed 100 characters")
    String registrationNumber,

    @NotBlank(message = "Medical council is required")
    @Size(max = 200, message = "Medical council must not exceed 200 characters")
    String medicalCouncil,

    Integer registrationYear,
    LocalDate expiryDate
) {}
