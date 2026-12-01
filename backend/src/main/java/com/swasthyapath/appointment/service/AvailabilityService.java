package com.swasthyapath.appointment.service;

import com.swasthyapath.appointment.dto.*;
import com.swasthyapath.appointment.entity.*;
import com.swasthyapath.appointment.repository.*;
import com.swasthyapath.clinic.entity.HealthcareFacility;
import com.swasthyapath.clinic.repository.HealthcareFacilityRepository;
import com.swasthyapath.common.exception.BadRequestException;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.provider.entity.ProviderProfile;
import com.swasthyapath.provider.repository.ProviderProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
@Transactional
public class AvailabilityService {

    private final ProviderScheduleRepository scheduleRepository;
    private final ProviderDateAvailabilityRepository dateAvailabilityRepository;
    private final ProviderBlockedDateRepository blockedDateRepository;
    private final AppointmentSlotRepository slotRepository;
    private final ProviderProfileRepository providerProfileRepository;
    private final HealthcareFacilityRepository facilityRepository;

    public AvailabilityService(
            ProviderScheduleRepository scheduleRepository,
            ProviderDateAvailabilityRepository dateAvailabilityRepository,
            ProviderBlockedDateRepository blockedDateRepository,
            AppointmentSlotRepository slotRepository,
            ProviderProfileRepository providerProfileRepository,
            HealthcareFacilityRepository facilityRepository
    ) {
        this.scheduleRepository = scheduleRepository;
        this.dateAvailabilityRepository = dateAvailabilityRepository;
        this.blockedDateRepository = blockedDateRepository;
        this.slotRepository = slotRepository;
        this.providerProfileRepository = providerProfileRepository;
        this.facilityRepository = facilityRepository;
    }

    public ProviderScheduleResponse createWeeklySchedule(UUID providerId, ProviderScheduleRequest request) {
        ProviderProfile provider = getProviderOrThrow(providerId);
        HealthcareFacility facility = getFacilityOrThrow(request.facilityId());

        validateTimeInterval(request.startTime(), request.endTime(), request.breakStartTime(), request.breakEndTime());

        ProviderSchedule schedule = new ProviderSchedule();
        schedule.setProvider(provider);
        schedule.setFacility(facility);
        schedule.setDayOfWeek(request.dayOfWeek());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setSlotDurationMinutes(request.slotDurationMinutes() != null ? request.slotDurationMinutes() : 30);
        schedule.setBreakStartTime(request.breakStartTime());
        schedule.setBreakEndTime(request.breakEndTime());
        schedule.setActive(request.active());

        ProviderSchedule saved = scheduleRepository.save(schedule);
        return mapToScheduleResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProviderScheduleResponse> getWeeklySchedules(UUID providerId) {
        return scheduleRepository.findByProviderIdAndActiveTrue(providerId).stream()
                .map(this::mapToScheduleResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProviderScheduleResponse> getFacilitySchedules(UUID facilityId) {
        getFacilityOrThrow(facilityId);
        return scheduleRepository.findByFacilityIdAndActiveTrue(facilityId).stream()
                .map(this::mapToScheduleResponse)
                .toList();
    }

    public ProviderScheduleResponse createScheduleForFacility(
            UUID facilityId,
            UUID providerId,
            ProviderScheduleRequest request,
            UUID actorUserId,
            boolean isPlatformAdmin
    ) {
        HealthcareFacility facility = getFacilityOrThrow(facilityId);
        if (!isPlatformAdmin && (facility.getCreatedByUserId() == null || !facility.getCreatedByUserId().equals(actorUserId))) {
            throw new com.swasthyapath.common.exception.ForbiddenException(
                    "You do not have permission to administer schedules for this facility.");
        }
        ProviderScheduleRequest scopedRequest = new ProviderScheduleRequest(
                facilityId,
                request.dayOfWeek(),
                request.startTime(),
                request.endTime(),
                request.slotDurationMinutes(),
                request.breakStartTime(),
                request.breakEndTime(),
                request.active()
        );
        return createWeeklySchedule(providerId, scopedRequest);
    }

    public ProviderDateAvailabilityResponse addDateAvailability(UUID providerId, ProviderDateAvailabilityRequest request) {
        ProviderProfile provider = getProviderOrThrow(providerId);
        HealthcareFacility facility = getFacilityOrThrow(request.facilityId());

        validateTimeInterval(request.startTime(), request.endTime(), request.breakStartTime(), request.breakEndTime());

        ProviderDateAvailability da = new ProviderDateAvailability();
        da.setProvider(provider);
        da.setFacility(facility);
        da.setAvailableDate(request.availableDate());
        da.setStartTime(request.startTime());
        da.setEndTime(request.endTime());
        da.setSlotDurationMinutes(request.slotDurationMinutes() != null ? request.slotDurationMinutes() : 30);
        da.setBreakStartTime(request.breakStartTime());
        da.setBreakEndTime(request.breakEndTime());
        da.setActive(request.active());

        ProviderDateAvailability saved = dateAvailabilityRepository.save(da);
        return mapToDateAvailResponse(saved);
    }

    public ProviderBlockedDateResponse addBlockedDate(UUID providerId, ProviderBlockedDateRequest request) {
        ProviderProfile provider = getProviderOrThrow(providerId);
        HealthcareFacility facility = request.facilityId() != null ? getFacilityOrThrow(request.facilityId()) : null;

        ProviderBlockedDate blocked = new ProviderBlockedDate();
        blocked.setProvider(provider);
        blocked.setFacility(facility);
        blocked.setBlockedDate(request.blockedDate());
        blocked.setReason(request.reason());

        ProviderBlockedDate saved = blockedDateRepository.save(blocked);
        return new ProviderBlockedDateResponse(
                saved.getId(),
                provider.getId(),
                facility != null ? facility.getId() : null,
                saved.getBlockedDate(),
                saved.getReason()
        );
    }

    @Transactional(readOnly = true)
    public List<ProviderBlockedDateResponse> getBlockedDates(UUID providerId) {
        return blockedDateRepository.findByProviderId(providerId).stream()
                .map(b -> new ProviderBlockedDateResponse(
                        b.getId(),
                        b.getProvider().getId(),
                        b.getFacility() != null ? b.getFacility().getId() : null,
                        b.getBlockedDate(),
                        b.getReason()
                ))
                .toList();
    }

    /**
     * Generates and returns available slots for a given provider, facility, and date.
     * Materializes slots from schedules/specific dates after checking against blocked dates.
     */
    public List<AppointmentSlotResponse> getOrGenerateAvailableSlots(UUID providerId, UUID facilityId, LocalDate date) {
        // 1. Check if date is blocked for this provider/facility
        if (blockedDateRepository.existsByProviderIdAndBlockedDateAndFacilityIdIsNull(providerId, date) ||
            blockedDateRepository.existsByProviderIdAndBlockedDateAndFacilityId(providerId, date, facilityId)) {
            return Collections.emptyList();
        }

        ProviderProfile provider = getProviderOrThrow(providerId);
        HealthcareFacility facility = getFacilityOrThrow(facilityId);

        // 2. Fetch specific date availability if any, otherwise fall back to recurring weekly schedule
        List<ProviderDateAvailability> dateAvails = dateAvailabilityRepository
                .findByProviderIdAndFacilityIdAndAvailableDateAndActiveTrue(providerId, facilityId, date);

        List<ProviderSchedule> schedules = Collections.emptyList();
        if (dateAvails.isEmpty()) {
            schedules = scheduleRepository
                    .findByProviderIdAndFacilityIdAndDayOfWeekAndActiveTrue(providerId, facilityId, date.getDayOfWeek());
        }

        if (dateAvails.isEmpty() && schedules.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. Generate slots for each window if not already persisted
        if (!dateAvails.isEmpty()) {
            for (ProviderDateAvailability da : dateAvails) {
                materializeSlots(provider, facility, date, da.getStartTime(), da.getEndTime(),
                        da.getSlotDurationMinutes(), da.getBreakStartTime(), da.getBreakEndTime());
            }
        } else {
            for (ProviderSchedule s : schedules) {
                materializeSlots(provider, facility, date, s.getStartTime(), s.getEndTime(),
                        s.getSlotDurationMinutes(), s.getBreakStartTime(), s.getBreakEndTime());
            }
        }

        // 4. Return all AVAILABLE slots for this provider, facility, and date
        return slotRepository.findByProviderIdAndFacilityIdAndSlotDateAndStatusOrderByStartTimeAsc(
                providerId, facilityId, date, SlotStatus.AVAILABLE
        ).stream().map(this::mapToSlotResponse).toList();
    }

    private void materializeSlots(
            ProviderProfile provider,
            HealthcareFacility facility,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            int durationMinutes,
            LocalTime breakStart,
            LocalTime breakEnd
    ) {
        LocalTime current = startTime;
        while (!current.plusMinutes(durationMinutes).isAfter(endTime)) {
            LocalTime next = current.plusMinutes(durationMinutes);

            // Skip slot if it overlaps with break window
            boolean inBreak = false;
            if (breakStart != null && breakEnd != null) {
                // Check overlap: start < breakEnd and next > breakStart
                if (current.isBefore(breakEnd) && next.isAfter(breakStart)) {
                    inBreak = true;
                }
            }

            if (!inBreak) {
                Optional<AppointmentSlot> existing = slotRepository
                        .findByProviderIdAndFacilityIdAndSlotDateAndStartTime(provider.getId(), facility.getId(), date, current);

                if (existing.isEmpty()) {
                    AppointmentSlot slot = new AppointmentSlot();
                    slot.setProvider(provider);
                    slot.setFacility(facility);
                    slot.setSlotDate(date);
                    slot.setStartTime(current);
                    slot.setEndTime(next);
                    slot.setStatus(SlotStatus.AVAILABLE);
                    slotRepository.save(slot);
                }
            }

            current = next;
        }
    }

    private void validateTimeInterval(LocalTime start, LocalTime end, LocalTime breakStart, LocalTime breakEnd) {
        if (!end.isAfter(start)) {
            throw new BadRequestException("Schedule end time must be after start time");
        }
        if (breakStart != null || breakEnd != null) {
            if (breakStart == null || breakEnd == null) {
                throw new BadRequestException("Both break start and break end time must be provided");
            }
            if (!breakEnd.isAfter(breakStart)) {
                throw new BadRequestException("Break end time must be after break start time");
            }
            if (breakStart.isBefore(start) || breakEnd.isAfter(end)) {
                throw new BadRequestException("Break interval must fall within start and end operating hours");
            }
        }
    }

    private ProviderProfile getProviderOrThrow(UUID providerId) {
        return providerProfileRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found with ID: " + providerId));
    }

    private HealthcareFacility getFacilityOrThrow(UUID facilityId) {
        return facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResourceNotFoundException("Healthcare facility not found with ID: " + facilityId));
    }

    private ProviderScheduleResponse mapToScheduleResponse(ProviderSchedule s) {
        return new ProviderScheduleResponse(
                s.getId(),
                s.getProvider().getId(),
                s.getProvider().getProfessionalName(),
                s.getFacility().getId(),
                s.getFacility().getName(),
                s.getDayOfWeek(),
                s.getStartTime(),
                s.getEndTime(),
                s.getSlotDurationMinutes(),
                s.getBreakStartTime(),
                s.getBreakEndTime(),
                s.isActive()
        );
    }

    private ProviderDateAvailabilityResponse mapToDateAvailResponse(ProviderDateAvailability da) {
        return new ProviderDateAvailabilityResponse(
                da.getId(),
                da.getProvider().getId(),
                da.getFacility().getId(),
                da.getAvailableDate(),
                da.getStartTime(),
                da.getEndTime(),
                da.getSlotDurationMinutes(),
                da.getBreakStartTime(),
                da.getBreakEndTime(),
                da.isActive()
        );
    }

    public AppointmentSlotResponse mapToSlotResponse(AppointmentSlot slot) {
        return new AppointmentSlotResponse(
                slot.getId(),
                slot.getProvider().getId(),
                slot.getProvider().getProfessionalName(),
                slot.getFacility().getId(),
                slot.getFacility().getName(),
                slot.getSlotDate(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.getStatus()
        );
    }
}
