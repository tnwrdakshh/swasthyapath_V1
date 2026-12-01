package com.swasthyapath.journey.dto;

import com.swasthyapath.clinic.entity.FacilityType;
import java.time.Instant;
import java.util.UUID;

public record JourneyInfoResponse(
        UUID facilityId,
        String facilityName,
        FacilityType facilityType,
        String addressLine,
        String city,
        String state,
        String postalCode,
        String fullAddress,
        Double latitude,
        Double longitude,
        String phone,
        String operatingHours,
        String accessibilityInfo,
        String googleMapsUrl,
        String openStreetMapUrl,
        UUID appointmentId,
        String bookingReference,
        Instant scheduledStart,
        String disclaimer
) {}
