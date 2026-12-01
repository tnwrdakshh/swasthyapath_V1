package com.swasthyapath.provider.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public record ProviderProfileRequest(
    @NotBlank(message = "Professional name is required")
    @Size(max = 150, message = "Professional name must not exceed 150 characters")
    String professionalName,

    @NotBlank(message = "Professional title is required")
    @Size(max = 100, message = "Professional title must not exceed 100 characters")
    String professionalTitle,

    Integer yearsOfExperience,

    @Size(max = 2000, message = "Biography must not exceed 2000 characters")
    String biography,

    @Size(max = 255, message = "Languages spoken must not exceed 255 characters")
    String languagesSpoken,

    Set<UUID> specialtyIds,

    @Valid
    List<QualificationDto> qualifications,

    @Valid
    ProfessionalRegistrationDto registration,

    @Valid
    List<ProviderFacilityDto> facilityAssociations
) {}
