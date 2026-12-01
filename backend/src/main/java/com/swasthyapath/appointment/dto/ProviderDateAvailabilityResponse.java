package com.swasthyapath.appointment.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ProviderDateAvailabilityResponse(
        UUID id,
        UUID providerId,
        UUID facilityId,
        LocalDate availableDate,
        LocalTime startTime,
        LocalTime endTime,
        int slotDurationMinutes,
        LocalTime breakStartTime,
        LocalTime breakEndTime,
        boolean active
) {}
