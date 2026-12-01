package com.swasthyapath.appointment.repository;

import com.swasthyapath.appointment.entity.AppointmentSlot;
import com.swasthyapath.appointment.entity.SlotStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlot, UUID> {

    List<AppointmentSlot> findByProviderIdAndFacilityIdAndSlotDateAndStatusOrderByStartTimeAsc(
            UUID providerId, UUID facilityId, LocalDate slotDate, SlotStatus status
    );

    List<AppointmentSlot> findByProviderIdAndSlotDateAndStatusOrderByStartTimeAsc(
            UUID providerId, LocalDate slotDate, SlotStatus status
    );

    Optional<AppointmentSlot> findByProviderIdAndFacilityIdAndSlotDateAndStartTime(
            UUID providerId, UUID facilityId, LocalDate slotDate, LocalTime startTime
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM AppointmentSlot s WHERE s.id = :id")
    Optional<AppointmentSlot> findByIdWithLock(@Param("id") UUID id);
}
