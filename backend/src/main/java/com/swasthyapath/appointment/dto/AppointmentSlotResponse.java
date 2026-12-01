package com.swasthyapath.appointment.dto;

import com.swasthyapath.appointment.entity.SlotStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AppointmentSlotResponse(
        UUID id,
        UUID providerId,
        String providerName,
        UUID facilityId,
        String facilityName,
        LocalDate slotDate,
        LocalTime startTime,
        LocalTime endTime,
        SlotStatus status
) {}
