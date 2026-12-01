package com.swasthyapath.appointment.service;

import com.swasthyapath.appointment.dto.*;
import com.swasthyapath.appointment.entity.*;
import com.swasthyapath.appointment.repository.AppointmentRepository;
import com.swasthyapath.appointment.repository.AppointmentSlotRepository;
import com.swasthyapath.appointment.repository.AppointmentStatusHistoryRepository;
import com.swasthyapath.clinic.entity.HealthcareFacility;
import com.swasthyapath.clinic.repository.HealthcareFacilityRepository;
import com.swasthyapath.common.domain.VerificationStatus;
import com.swasthyapath.common.exception.BadRequestException;
import com.swasthyapath.common.exception.ConflictException;
import com.swasthyapath.common.exception.ForbiddenException;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.identity.entity.RoleName;
import com.swasthyapath.identity.entity.User;
import com.swasthyapath.identity.repository.UserRepository;
import com.swasthyapath.notification.entity.NotificationType;
import com.swasthyapath.notification.service.NotificationService;
import com.swasthyapath.provider.entity.ProviderProfile;
import com.swasthyapath.provider.repository.ProviderProfileRepository;
import com.swasthyapath.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentSlotRepository slotRepository;
    private final AppointmentStatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;
    private final ProviderProfileRepository providerProfileRepository;
    private final HealthcareFacilityRepository facilityRepository;
    private final NotificationService notificationService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            AppointmentSlotRepository slotRepository,
            AppointmentStatusHistoryRepository statusHistoryRepository,
            UserRepository userRepository,
            ProviderProfileRepository providerProfileRepository,
            HealthcareFacilityRepository facilityRepository,
            NotificationService notificationService
    ) {
        this.appointmentRepository = appointmentRepository;
        this.slotRepository = slotRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userRepository = userRepository;
        this.providerProfileRepository = providerProfileRepository;
        this.facilityRepository = facilityRepository;
        this.notificationService = notificationService;
    }

    /**
     * Books an appointment with pessimistic write lock on the target slot.
     * Prevents duplicate and concurrent bookings.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AppointmentResponse bookAppointment(UUID patientUserId, BookingRequest request) {
        User patient = userRepository.findById(patientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient user not found with ID: " + patientUserId));

        // 1. Acquire pessimistic lock on the slot
        AppointmentSlot slot = slotRepository.findByIdWithLock(request.slotId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment slot not found with ID: " + request.slotId()));

        // 2. Revalidate slot availability under the lock
        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new ConflictException("The requested appointment slot is no longer available (current status: " + slot.getStatus() + ")");
        }

        // 3. Revalidate provider profile verification status
        ProviderProfile provider = slot.getProvider();
        if (provider.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new BadRequestException("Appointments cannot be booked with an unverified provider");
        }

        // 4. Mark slot as BOOKED
        slot.setStatus(SlotStatus.BOOKED);
        slotRepository.save(slot);

        // 5. Convert date and time to Instant (assuming Asia/Kolkata zone)
        ZoneId zone = ZoneId.of("Asia/Kolkata");
        Instant startInstant = ZonedDateTime.of(slot.getSlotDate(), slot.getStartTime(), zone).toInstant();
        Instant endInstant = ZonedDateTime.of(slot.getSlotDate(), slot.getEndTime(), zone).toInstant();

        // 6. Create appointment record
        String bookingRef = "SP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Appointment appointment = new Appointment();
        appointment.setBookingReference(bookingRef);
        appointment.setPatient(patient);
        appointment.setProvider(provider);
        appointment.setFacility(slot.getFacility());
        appointment.setSlot(slot);
        appointment.setScheduledStart(startInstant);
        appointment.setScheduledEnd(endInstant);
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setReasonForVisit(request.reasonForVisit());

        Appointment saved = appointmentRepository.save(appointment);

        // 7. Record initial status history
        recordHistory(saved, null, AppointmentStatus.CONFIRMED, "Initial booking confirmation", patientUserId);

        // 8. Record non-sensitive appointment notifications
        notificationService.recordSafely(
                patientUserId,
                NotificationType.BOOKING_CONFIRMED,
                "Appointment Confirmed (" + bookingRef + ")",
                "Your appointment with " + provider.getProfessionalName() + " at " + slot.getFacility().getName()
                        + " on " + slot.getSlotDate() + " at " + slot.getStartTime() + " is confirmed.",
                "APPOINTMENT",
                saved.getId()
        );
        notificationService.recordSafely(
                provider.getUserId(),
                NotificationType.BOOKING_CONFIRMED,
                "New Appointment (" + bookingRef + ")",
                "An appointment has been booked at " + slot.getFacility().getName()
                        + " on " + slot.getSlotDate() + " at " + slot.getStartTime() + ".",
                "APPOINTMENT",
                saved.getId()
        );

        return mapToResponse(saved);
    }

    /**
     * Reschedules an appointment by releasing current slot and acquiring new slot under lock.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AppointmentResponse rescheduleAppointment(UUID appointmentId, RescheduleRequest request, UserPrincipal actor) {
        Appointment appointment = getAppointmentOrThrow(appointmentId);
        checkManagePermission(appointment, actor);

        if (appointment.getStatus() == AppointmentStatus.CANCELLED ||
            appointment.getStatus() == AppointmentStatus.COMPLETED ||
            appointment.getStatus() == AppointmentStatus.REJECTED) {
            throw new BadRequestException("Cannot reschedule appointment with status: " + appointment.getStatus());
        }

        // Lock target new slot
        AppointmentSlot newSlot = slotRepository.findByIdWithLock(request.newSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("New slot not found with ID: " + request.newSlotId()));

        if (newSlot.getStatus() != SlotStatus.AVAILABLE) {
            throw new ConflictException("The requested new slot is not available");
        }

        // Release old slot
        AppointmentSlot oldSlot = appointment.getSlot();
        oldSlot.setStatus(SlotStatus.AVAILABLE);
        slotRepository.save(oldSlot);

        // Claim new slot
        newSlot.setStatus(SlotStatus.BOOKED);
        slotRepository.save(newSlot);

        // Update appointment times and slot
        ZoneId zone = ZoneId.of("Asia/Kolkata");
        Instant newStart = ZonedDateTime.of(newSlot.getSlotDate(), newSlot.getStartTime(), zone).toInstant();
        Instant newEnd = ZonedDateTime.of(newSlot.getSlotDate(), newSlot.getEndTime(), zone).toInstant();

        appointment.setSlot(newSlot);
        appointment.setFacility(newSlot.getFacility());
        appointment.setScheduledStart(newStart);
        appointment.setScheduledEnd(newEnd);

        Appointment updated = appointmentRepository.save(appointment);

        recordHistory(updated, appointment.getStatus(), appointment.getStatus(),
                "Rescheduled to " + newSlot.getSlotDate() + " " + newSlot.getStartTime() + (request.reason() != null ? ": " + request.reason() : ""),
                actor.getId());

        notificationService.recordSafely(
                updated.getPatient().getId(),
                NotificationType.BOOKING_RESCHEDULED,
                "Appointment Rescheduled (" + updated.getBookingReference() + ")",
                "Your appointment has been rescheduled to " + newSlot.getSlotDate() + " at " + newSlot.getStartTime() + ".",
                "APPOINTMENT",
                updated.getId()
        );

        return mapToResponse(updated);
    }

    /**
     * Cancels an appointment and restores slot availability.
     */
    public AppointmentResponse cancelAppointment(UUID appointmentId, CancellationRequest request, UserPrincipal actor) {
        Appointment appointment = getAppointmentOrThrow(appointmentId);
        checkManagePermission(appointment, actor);

        if (appointment.getStatus() == AppointmentStatus.CANCELLED ||
            appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("Appointment cannot be cancelled in status: " + appointment.getStatus());
        }

        AppointmentStatus previousStatus = appointment.getStatus();
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(request.cancellationReason());
        appointment.setCancelledByUserId(actor.getId());
        appointment.setCancelledAt(Instant.now());

        // Release slot back to AVAILABLE
        AppointmentSlot slot = appointment.getSlot();
        if (slot != null) {
            slot.setStatus(SlotStatus.AVAILABLE);
            slotRepository.save(slot);
        }

        Appointment updated = appointmentRepository.save(appointment);
        recordHistory(updated, previousStatus, AppointmentStatus.CANCELLED, request.cancellationReason(), actor.getId());

        notificationService.recordSafely(
                updated.getPatient().getId(),
                NotificationType.BOOKING_CANCELLED,
                "Appointment Cancelled (" + updated.getBookingReference() + ")",
                "Your appointment scheduled for " + updated.getSlot().getSlotDate() + " has been cancelled.",
                "APPOINTMENT",
                updated.getId()
        );

        return mapToResponse(updated);
    }

    /**
     * Updates appointment status (for providers or admins).
     */
    public AppointmentResponse updateStatus(UUID appointmentId, StatusUpdateRequest request, UserPrincipal actor) {
        Appointment appointment = getAppointmentOrThrow(appointmentId);
        checkStatusUpdatePermission(appointment, actor);

        AppointmentStatus current = appointment.getStatus();
        AppointmentStatus target = request.status();

        validateStatusTransition(current, target);

        appointment.setStatus(target);
        if (target == AppointmentStatus.CANCELLED || target == AppointmentStatus.REJECTED) {
            // Free slot
            AppointmentSlot slot = appointment.getSlot();
            if (slot != null) {
                slot.setStatus(SlotStatus.AVAILABLE);
                slotRepository.save(slot);
            }
        }

        Appointment updated = appointmentRepository.save(appointment);
        recordHistory(updated, current, target, request.reason(), actor.getId());

        notificationService.recordSafely(
                updated.getPatient().getId(),
                NotificationType.STATUS_UPDATED,
                "Appointment Status Updated (" + updated.getBookingReference() + ")",
                "Your appointment status is now " + target + ".",
                "APPOINTMENT",
                updated.getId()
        );

        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(UUID appointmentId, UserPrincipal actor) {
        Appointment appointment = getAppointmentOrThrow(appointmentId);
        checkViewPermission(appointment, actor);
        return mapToResponse(appointment);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getMyAppointments(UserPrincipal actor, Pageable pageable) {
        if (hasRole(actor, RoleName.PATIENT)) {
            return appointmentRepository.findByPatientIdOrderByScheduledStartDesc(actor.getId(), pageable)
                    .map(this::mapToResponse);
        } else if (hasRole(actor, RoleName.DOCTOR)) {
            ProviderProfile profile = providerProfileRepository.findByUserId(actor.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found for doctor"));
            return appointmentRepository.findByProviderIdOrderByScheduledStartDesc(profile.getId(), pageable)
                    .map(this::mapToResponse);
        } else {
            return appointmentRepository.findByPatientIdOrderByScheduledStartDesc(actor.getId(), pageable)
                    .map(this::mapToResponse);
        }
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getFacilityAppointments(UUID facilityId, UserPrincipal actor, Pageable pageable) {
        HealthcareFacility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResourceNotFoundException("HealthcareFacility", "id", facilityId));

        if (!isAuthorizedForFacility(facility, actor)) {
            throw new ForbiddenException("You do not have permission to view appointments for this facility.");
        }

        return appointmentRepository.findByFacilityIdOrderByScheduledStartDesc(facilityId, pageable)
                .map(this::mapToResponse);
    }

    private void recordHistory(Appointment appointment, AppointmentStatus from, AppointmentStatus to, String reason, UUID changedBy) {
        AppointmentStatusHistory history = new AppointmentStatusHistory();
        history.setAppointment(appointment);
        history.setFromStatus(from);
        history.setToStatus(to);
        history.setReason(reason);
        history.setChangedByUserId(changedBy);
        statusHistoryRepository.save(history);
    }

    private void validateStatusTransition(AppointmentStatus from, AppointmentStatus to) {
        if (from == to) {
            return;
        }
        if (from == AppointmentStatus.CANCELLED || from == AppointmentStatus.COMPLETED || from == AppointmentStatus.REJECTED) {
            throw new BadRequestException("Cannot transition terminal appointment status from " + from + " to " + to);
        }
    }

    private void checkManagePermission(Appointment appointment, UserPrincipal actor) {
        // Patient can manage own booking
        if (appointment.getPatient().getId().equals(actor.getId())) {
            return;
        }
        // Doctor can manage appointments for their profile
        if (hasRole(actor, RoleName.DOCTOR) && appointment.getProvider().getUserId().equals(actor.getId())) {
            return;
        }
        // Platform admin or permitted facility admin can manage
        if (isAuthorizedForFacility(appointment.getFacility(), actor)) {
            return;
        }
        throw new ForbiddenException("You do not have permission to modify this appointment");
    }

    private void checkStatusUpdatePermission(Appointment appointment, UserPrincipal actor) {
        // Doctors and permitted facility/platform admins can update attendance/status
        if (hasRole(actor, RoleName.DOCTOR) && appointment.getProvider().getUserId().equals(actor.getId())) {
            return;
        }
        if (isAuthorizedForFacility(appointment.getFacility(), actor)) {
            return;
        }
        throw new ForbiddenException("You do not have permission to update the status of this appointment");
    }

    private void checkViewPermission(Appointment appointment, UserPrincipal actor) {
        if (appointment.getPatient().getId().equals(actor.getId())) {
            return;
        }
        if (appointment.getProvider().getUserId().equals(actor.getId())) {
            return;
        }
        if (isAuthorizedForFacility(appointment.getFacility(), actor)) {
            return;
        }
        throw new ForbiddenException("You are not authorized to view this appointment");
    }

    private boolean isAuthorizedForFacility(HealthcareFacility facility, UserPrincipal actor) {
        if (hasRole(actor, RoleName.PLATFORM_ADMIN)) {
            return true;
        }
        if (hasRole(actor, RoleName.HOSPITAL_ADMIN) || hasRole(actor, RoleName.CLINIC_ADMIN)) {
            return facility.getCreatedByUserId() != null && facility.getCreatedByUserId().equals(actor.getId());
        }
        return false;
    }

    private boolean hasRole(UserPrincipal actor, RoleName role) {
        return actor.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role.name()));
    }

    private Appointment getAppointmentOrThrow(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));
    }

    public AppointmentResponse mapToResponse(Appointment a) {
        List<StatusHistoryResponse> historyList = statusHistoryRepository.findByAppointmentIdOrderByCreatedAtAsc(a.getId())
                .stream()
                .map(h -> new StatusHistoryResponse(
                        h.getId(),
                        h.getFromStatus(),
                        h.getToStatus(),
                        h.getReason(),
                        h.getChangedByUserId(),
                        h.getCreatedAt()
                ))
                .toList();

        return new AppointmentResponse(
                a.getId(),
                a.getBookingReference(),
                a.getPatient().getId(),
                a.getPatient().getFullName(),
                a.getPatient().getEmail(),
                a.getPatient().getPhone(),
                a.getProvider().getId(),
                a.getProvider().getProfessionalName(),
                a.getProvider().getProfessionalTitle(),
                a.getFacility().getId(),
                a.getFacility().getName(),
                a.getFacility().getAddressLine() + ", " + a.getFacility().getCity(),
                a.getSlot().getId(),
                a.getScheduledStart(),
                a.getScheduledEnd(),
                a.getStatus(),
                a.getReasonForVisit(),
                a.getCancellationReason(),
                a.getCancelledByUserId(),
                a.getCancelledAt(),
                historyList,
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
    }
}
