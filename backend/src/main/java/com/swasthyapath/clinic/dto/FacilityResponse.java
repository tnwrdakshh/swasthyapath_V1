package com.swasthyapath.clinic.dto;

import com.swasthyapath.clinic.entity.FacilityType;
import com.swasthyapath.clinic.entity.HealthcareFacility;
import com.swasthyapath.common.domain.VerificationStatus;

import java.time.Instant;
import java.util.UUID;

public record FacilityResponse(
        UUID id,
        String name,
        FacilityType facilityType,
        String addressLine,
        String city,
        String state,
        String postalCode,
        Double latitude,
        Double longitude,
        String phone,
        String email,
        String operatingHours,
        String accessibilityInfo,
        VerificationStatus verificationStatus,
        Instant createdAt,
        Instant updatedAt
) {
    public static FacilityResponse from(HealthcareFacility facility) {
        return new FacilityResponse(
                facility.getId(),
                facility.getName(),
                facility.getFacilityType(),
                facility.getAddressLine(),
                facility.getCity(),
                facility.getState(),
                facility.getPostalCode(),
                facility.getLatitude(),
                facility.getLongitude(),
                facility.getPhone(),
                facility.getEmail(),
                facility.getOperatingHours(),
                facility.getAccessibilityInfo(),
                facility.getVerificationStatus(),
                facility.getCreatedAt(),
                facility.getUpdatedAt()
        );
    }
}
