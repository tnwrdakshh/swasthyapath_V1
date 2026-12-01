package com.swasthyapath.discovery.dto;

import com.swasthyapath.common.domain.VerificationStatus;

import java.util.UUID;

public record ProviderSearchCriteria(
    String query,
    UUID specialtyId,
    String specialtySlug,
    String city,
    String state,
    UUID facilityId,
    VerificationStatus verificationStatus,
    Integer minExperience,
    int page,
    int size
) {
    public ProviderSearchCriteria {
        if (page < 0) page = 0;
        if (size <= 0 || size > 100) size = 20;
    }
}
