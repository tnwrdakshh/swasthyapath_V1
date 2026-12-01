package com.swasthyapath.appointment.repository;

import com.swasthyapath.appointment.entity.ProviderBlockedDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ProviderBlockedDateRepository extends JpaRepository<ProviderBlockedDate, UUID> {
    List<ProviderBlockedDate> findByProviderIdAndBlockedDate(UUID providerId, LocalDate date);
    boolean existsByProviderIdAndBlockedDateAndFacilityIdIsNull(UUID providerId, LocalDate date);
    boolean existsByProviderIdAndBlockedDateAndFacilityId(UUID providerId, LocalDate date, UUID facilityId);
    List<ProviderBlockedDate> findByProviderId(UUID providerId);
}
