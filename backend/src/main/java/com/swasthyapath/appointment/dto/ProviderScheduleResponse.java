package com.swasthyapath.appointment.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public record ProviderScheduleResponse(
        UUID id,
        UUID providerId,
        String providerName,
        UUID facilityId,
        String facilityName,
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        int slotDurationMinutes,
        LocalTime breakStartTime,
        LocalTime breakEndTime,
        boolean active
) {}
