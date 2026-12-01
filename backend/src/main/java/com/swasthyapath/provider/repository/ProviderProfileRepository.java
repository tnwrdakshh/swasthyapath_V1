package com.swasthyapath.provider.repository;

import com.swasthyapath.provider.entity.ProviderProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, UUID>,
        JpaSpecificationExecutor<ProviderProfile> {

    Optional<ProviderProfile> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);
}
