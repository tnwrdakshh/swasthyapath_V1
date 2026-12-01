package com.swasthyapath.provider.repository;

import com.swasthyapath.provider.entity.ProviderFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProviderFacilityRepository extends JpaRepository<ProviderFacility, UUID> {
    List<ProviderFacility> findByProviderId(UUID providerId);
    List<ProviderFacility> findByFacilityId(UUID facilityId);
    boolean existsByProviderIdAndFacilityId(UUID providerId, UUID facilityId);
    void deleteByProviderIdAndFacilityId(UUID providerId, UUID facilityId);
}
