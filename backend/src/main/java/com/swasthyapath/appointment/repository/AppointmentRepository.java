package com.swasthyapath.appointment.repository;

import com.swasthyapath.appointment.entity.Appointment;
import com.swasthyapath.appointment.entity.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    Optional<Appointment> findByBookingReference(String bookingReference);

    Optional<Appointment> findBySlotId(UUID slotId);

    Page<Appointment> findByPatientIdOrderByScheduledStartDesc(UUID patientId, Pageable pageable);

    Page<Appointment> findByProviderIdOrderByScheduledStartDesc(UUID providerId, Pageable pageable);

    Page<Appointment> findByFacilityIdOrderByScheduledStartDesc(UUID facilityId, Pageable pageable);

    Page<Appointment> findByPatientIdAndStatusOrderByScheduledStartDesc(UUID patientId, AppointmentStatus status, Pageable pageable);

    Page<Appointment> findByProviderIdAndStatusOrderByScheduledStartDesc(UUID providerId, AppointmentStatus status, Pageable pageable);
}
