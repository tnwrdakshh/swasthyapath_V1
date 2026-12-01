package com.swasthyapath.provider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record ProviderFacilityDto(
    @NotNull(message = "Facility ID is required")
    UUID facilityId,
    String facilityName,
    @NotBlank(message = "Relationship type is required")
    String relationshipType,
    BigDecimal consultationFee,
    String currency,
    boolean active
) {}
