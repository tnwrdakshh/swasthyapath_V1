package com.swasthyapath.clinic.dto;

import com.swasthyapath.clinic.entity.FacilityType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FacilityRequest(
        @NotBlank(message = "Facility name is required")
        @Size(max = 200, message = "Facility name must not exceed 200 characters")
        String name,

        @NotNull(message = "Facility type is required")
        FacilityType facilityType,

        @NotBlank(message = "Address line is required")
        @Size(max = 300, message = "Address line must not exceed 300 characters")
        String addressLine,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        @NotBlank(message = "State is required")
        @Size(max = 100, message = "State must not exceed 100 characters")
        String state,

        @Size(max = 20, message = "Postal code must not exceed 20 characters")
        String postalCode,

        Double latitude,
        Double longitude,

        @Size(max = 30, message = "Phone must not exceed 30 characters")
        String phone,

        @Email(message = "Email must be valid")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Size(max = 255, message = "Operating hours must not exceed 255 characters")
        String operatingHours,

        String accessibilityInfo
) {}
