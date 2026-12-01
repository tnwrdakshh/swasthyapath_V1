package com.swasthyapath.provider.repository;

import com.swasthyapath.provider.entity.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SpecialtyRepository extends JpaRepository<Specialty, UUID> {

    Optional<Specialty> findBySlugIgnoreCase(String slug);

    List<Specialty> findAllByOrderByNameAsc();
}
