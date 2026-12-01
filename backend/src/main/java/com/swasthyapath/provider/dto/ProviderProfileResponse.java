package com.swasthyapath.provider.dto;

import com.swasthyapath.common.domain.VerificationStatus;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record ProviderProfileResponse(
    UUID id,
    UUID userId,
    String professionalName,
    String professionalTitle,
    Integer yearsOfExperience,
    String biography,
    String languagesSpoken,
    VerificationStatus verificationStatus,
    String verificationNotes,
    Instant verifiedAt,
    UUID verifiedByUserId,
    Set<SpecialtyResponse> specialties,
    List<QualificationDto> qualifications,
    ProfessionalRegistrationDto registration,
    List<ProviderFacilityDto> facilityAssociations,
    Instant createdAt,
    Instant updatedAt
) {}
