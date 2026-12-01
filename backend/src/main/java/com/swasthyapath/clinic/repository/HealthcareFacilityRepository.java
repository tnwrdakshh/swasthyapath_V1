package com.swasthyapath.clinic.repository;

import com.swasthyapath.clinic.entity.HealthcareFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HealthcareFacilityRepository extends JpaRepository<HealthcareFacility, UUID>,
        JpaSpecificationExecutor<HealthcareFacility> {
    List<HealthcareFacility> findByCreatedByUserIdOrderByNameAsc(UUID createdByUserId);
}
