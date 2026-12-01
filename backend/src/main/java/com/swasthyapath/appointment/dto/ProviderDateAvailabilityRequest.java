package com.swasthyapath.appointment.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ProviderDateAvailabilityRequest(
        @NotNull(message = "Facility ID is required")
        UUID facilityId,

        @NotNull(message = "Available date is required")
        LocalDate availableDate,

        @NotNull(message = "Start time is required")
        LocalTime startTime,

        @NotNull(message = "End time is required")
        LocalTime endTime,

        Integer slotDurationMinutes,
        LocalTime breakStartTime,
        LocalTime breakEndTime,
        boolean active
) {}
