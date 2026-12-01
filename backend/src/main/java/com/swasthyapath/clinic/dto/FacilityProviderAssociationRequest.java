package com.swasthyapath.clinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record FacilityProviderAssociationRequest(
        @NotNull(message = "Provider ID is required")
        UUID providerId,

        @NotBlank(message = "Relationship type is required")
        String relationshipType,

        BigDecimal consultationFee,
        String currency,
        boolean active
) {}
