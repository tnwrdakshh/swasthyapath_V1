package com.swasthyapath.appointment.repository;

import com.swasthyapath.appointment.entity.ProviderSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

@Repository
public interface ProviderScheduleRepository extends JpaRepository<ProviderSchedule, UUID> {
    List<ProviderSchedule> findByProviderIdAndActiveTrue(UUID providerId);
    List<ProviderSchedule> findByProviderIdAndFacilityIdAndActiveTrue(UUID providerId, UUID facilityId);
    List<ProviderSchedule> findByProviderIdAndFacilityIdAndDayOfWeekAndActiveTrue(UUID providerId, UUID facilityId, DayOfWeek dayOfWeek);
    List<ProviderSchedule> findByFacilityIdAndActiveTrue(UUID facilityId);
}
