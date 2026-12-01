package com.swasthyapath.provider.service;

import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.provider.dto.SpecialtyResponse;
import com.swasthyapath.provider.entity.Specialty;
import com.swasthyapath.provider.repository.SpecialtyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SpecialtyService {

    private final SpecialtyRepository specialtyRepository;

    public SpecialtyService(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }

    public List<SpecialtyResponse> getAllSpecialties() {
        return specialtyRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public SpecialtyResponse getSpecialtyById(UUID id) {
        Specialty specialty = specialtyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialty not found with ID: " + id));
        return mapToResponse(specialty);
    }

    public SpecialtyResponse getSpecialtyBySlug(String slug) {
        Specialty specialty = specialtyRepository.findBySlugIgnoreCase(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Specialty not found with slug: " + slug));
        return mapToResponse(specialty);
    }

    public SpecialtyResponse mapToResponse(Specialty s) {
        return new SpecialtyResponse(
                s.getId(),
                s.getName(),
                s.getSlug(),
                s.getDescription()
        );
    }
}
