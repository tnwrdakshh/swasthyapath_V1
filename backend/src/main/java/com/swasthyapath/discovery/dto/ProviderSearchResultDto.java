package com.swasthyapath.discovery.dto;

import com.swasthyapath.common.domain.VerificationStatus;
import com.swasthyapath.provider.dto.ProviderFacilityDto;
import com.swasthyapath.provider.dto.SpecialtyResponse;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public record ProviderSearchResultDto(
    UUID providerId,
    UUID userId,
    String professionalName,
    String professionalTitle,
    Integer yearsOfExperience,
    String biography,
    String languagesSpoken,
    VerificationStatus verificationStatus,
    Set<SpecialtyResponse> specialties,
    List<ProviderFacilityDto> facilityAssociations
) {}
