package com.swasthyapath.appointment.dto;

import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public record ProviderScheduleRequest(
        @NotNull(message = "Facility ID is required")
        UUID facilityId,

        @NotNull(message = "Day of week is required")
        DayOfWeek dayOfWeek,

        @NotNull(message = "Start time is required")
        LocalTime startTime,

        @NotNull(message = "End time is required")
        LocalTime endTime,

        Integer slotDurationMinutes,
        LocalTime breakStartTime,
        LocalTime breakEndTime,
        boolean active
) {}
