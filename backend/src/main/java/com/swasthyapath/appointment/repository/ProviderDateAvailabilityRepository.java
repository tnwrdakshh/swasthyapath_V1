package com.swasthyapath.appointment.repository;

import com.swasthyapath.appointment.entity.ProviderDateAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ProviderDateAvailabilityRepository extends JpaRepository<ProviderDateAvailability, UUID> {
    List<ProviderDateAvailability> findByProviderIdAndAvailableDateAndActiveTrue(UUID providerId, LocalDate date);
    List<ProviderDateAvailability> findByProviderIdAndFacilityIdAndAvailableDateAndActiveTrue(UUID providerId, UUID facilityId, LocalDate date);
}
