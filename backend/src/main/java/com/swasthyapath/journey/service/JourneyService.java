package com.swasthyapath.journey.service;

import com.swasthyapath.appointment.entity.Appointment;
import com.swasthyapath.appointment.repository.AppointmentRepository;
import com.swasthyapath.clinic.entity.HealthcareFacility;
import com.swasthyapath.clinic.repository.HealthcareFacilityRepository;
import com.swasthyapath.common.exception.ForbiddenException;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.identity.entity.RoleName;
import com.swasthyapath.journey.dto.JourneyInfoResponse;
import com.swasthyapath.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class JourneyService {

    private static final String LOGISTICAL_DISCLAIMER =
            "Navigation links use facility-provided address and coordinates. " +
            "Travel duration, transport availability, and fares depend on external conditions.";

    private final HealthcareFacilityRepository facilityRepository;
    private final AppointmentRepository appointmentRepository;

    public JourneyService(
            HealthcareFacilityRepository facilityRepository,
            AppointmentRepository appointmentRepository
    ) {
        this.facilityRepository = facilityRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public JourneyInfoResponse getFacilityJourneyInfo(UUID facilityId) {
        HealthcareFacility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResourceNotFoundException("HealthcareFacility", "id", facilityId));
        return buildJourneyResponse(facility, null, null, null);
    }

    public JourneyInfoResponse getAppointmentJourneyInfo(UUID appointmentId, UserPrincipal actor) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));

        boolean isPatient = appointment.getPatient().getId().equals(actor.getId());
        boolean isProvider = appointment.getProvider().getUserId().equals(actor.getId());
        boolean isPlatformAdmin = actor.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + RoleName.PLATFORM_ADMIN.name()));
        boolean isFacilityAdmin = actor.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + RoleName.CLINIC_ADMIN.name())
                        || a.getAuthority().equals("ROLE_" + RoleName.HOSPITAL_ADMIN.name()))
                && appointment.getFacility().getCreatedByUserId() != null
                && appointment.getFacility().getCreatedByUserId().equals(actor.getId());

        if (!isPatient && !isProvider && !isPlatformAdmin && !isFacilityAdmin) {
            throw new ForbiddenException("You are not authorized to access journey details for this appointment");
        }

        return buildJourneyResponse(
                appointment.getFacility(),
                appointment.getId(),
                appointment.getBookingReference(),
                appointment.getScheduledStart()
        );
    }

    private JourneyInfoResponse buildJourneyResponse(
            HealthcareFacility facility,
            UUID appointmentId,
            String bookingReference,
            Instant scheduledStart
    ) {
        String fullAddress = buildFullAddress(facility);
        String googleMapsUrl;
        String openStreetMapUrl;

        if (facility.getLatitude() != null && facility.getLongitude() != null) {
            String coords = facility.getLatitude() + "," + facility.getLongitude();
            googleMapsUrl = "https://www.google.com/maps/search/?api=1&query=" + coords;
            openStreetMapUrl = "https://www.openstreetmap.org/?mlat=" + facility.getLatitude()
                    + "&mlon=" + facility.getLongitude() + "#map=16/" + facility.getLatitude() + "/" + facility.getLongitude();
        } else {
            String encoded = URLEncoder.encode(fullAddress, StandardCharsets.UTF_8);
            googleMapsUrl = "https://www.google.com/maps/search/?api=1&query=" + encoded;
            openStreetMapUrl = "https://www.openstreetmap.org/search?query=" + encoded;
        }

        return new JourneyInfoResponse(
                facility.getId(),
                facility.getName(),
                facility.getFacilityType(),
                facility.getAddressLine(),
                facility.getCity(),
                facility.getState(),
                facility.getPostalCode(),
                fullAddress,
                facility.getLatitude(),
                facility.getLongitude(),
                facility.getPhone(),
                facility.getOperatingHours(),
                facility.getAccessibilityInfo(),
                googleMapsUrl,
                openStreetMapUrl,
                appointmentId,
                bookingReference,
                scheduledStart,
                LOGISTICAL_DISCLAIMER
        );
    }

    private String buildFullAddress(HealthcareFacility facility) {
        StringBuilder sb = new StringBuilder();
        sb.append(facility.getName()).append(", ");
        sb.append(facility.getAddressLine()).append(", ");
        sb.append(facility.getCity()).append(", ");
        sb.append(facility.getState());
        if (facility.getPostalCode() != null && !facility.getPostalCode().isBlank()) {
            sb.append(" ").append(facility.getPostalCode());
        }
        return sb.toString();
    }
}
