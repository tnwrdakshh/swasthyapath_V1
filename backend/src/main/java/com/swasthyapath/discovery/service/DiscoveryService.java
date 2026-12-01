package com.swasthyapath.discovery.service;

import com.swasthyapath.clinic.entity.HealthcareFacility;
import com.swasthyapath.discovery.dto.ProviderSearchCriteria;
import com.swasthyapath.discovery.dto.ProviderSearchResultDto;
import com.swasthyapath.provider.dto.ProviderFacilityDto;
import com.swasthyapath.provider.dto.SpecialtyResponse;
import com.swasthyapath.provider.entity.ProviderFacility;
import com.swasthyapath.provider.entity.ProviderProfile;
import com.swasthyapath.provider.entity.Specialty;
import com.swasthyapath.provider.repository.ProviderProfileRepository;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DiscoveryService {

    private final ProviderProfileRepository providerProfileRepository;

    public DiscoveryService(ProviderProfileRepository providerProfileRepository) {
        this.providerProfileRepository = providerProfileRepository;
    }

    public Page<ProviderSearchResultDto> searchProviders(ProviderSearchCriteria criteria) {
        Specification<ProviderProfile> spec = (root, query, cb) -> {
            query.distinct(true);
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.verificationStatus() != null) {
                predicates.add(cb.equal(root.get("verificationStatus"), criteria.verificationStatus()));
            }

            if (criteria.minExperience() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("yearsOfExperience"), criteria.minExperience()));
            }

            if (criteria.specialtyId() != null || criteria.specialtySlug() != null) {
                Join<ProviderProfile, Specialty> specialtyJoin = root.join("specialties", JoinType.INNER);
                if (criteria.specialtyId() != null) {
                    predicates.add(cb.equal(specialtyJoin.get("id"), criteria.specialtyId()));
                }
                if (criteria.specialtySlug() != null && !criteria.specialtySlug().isBlank()) {
                    predicates.add(cb.equal(cb.lower(specialtyJoin.get("slug")), criteria.specialtySlug().toLowerCase()));
                }
            }

            if (criteria.facilityId() != null || (criteria.city() != null && !criteria.city().isBlank()) || (criteria.state() != null && !criteria.state().isBlank())) {
                Join<ProviderProfile, ProviderFacility> pfJoin = root.join("facilityAssociations", JoinType.INNER);
                Join<ProviderFacility, HealthcareFacility> facilityJoin = pfJoin.join("facility", JoinType.INNER);

                if (criteria.facilityId() != null) {
                    predicates.add(cb.equal(facilityJoin.get("id"), criteria.facilityId()));
                }
                if (criteria.city() != null && !criteria.city().isBlank()) {
                    predicates.add(cb.like(cb.lower(facilityJoin.get("city")), "%" + criteria.city().toLowerCase() + "%"));
                }
                if (criteria.state() != null && !criteria.state().isBlank()) {
                    predicates.add(cb.like(cb.lower(facilityJoin.get("state")), "%" + criteria.state().toLowerCase() + "%"));
                }
            }

            if (criteria.query() != null && !criteria.query().isBlank()) {
                String pattern = "%" + criteria.query().toLowerCase() + "%";
                Predicate matchName = cb.like(cb.lower(root.get("professionalName")), pattern);
                Predicate matchTitle = cb.like(cb.lower(root.get("professionalTitle")), pattern);
                Predicate matchBio = cb.like(cb.lower(root.get("biography")), pattern);
                predicates.add(cb.or(matchName, matchTitle, matchBio));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(criteria.page(), criteria.size(), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProviderProfile> page = providerProfileRepository.findAll(spec, pageable);

        return page.map(this::mapToSearchResult);
    }

    private ProviderSearchResultDto mapToSearchResult(ProviderProfile profile) {
        Set<SpecialtyResponse> specialties = profile.getSpecialties().stream()
                .map(s -> new SpecialtyResponse(s.getId(), s.getName(), s.getSlug(), s.getDescription()))
                .collect(Collectors.toSet());

        List<ProviderFacilityDto> facilities = profile.getFacilityAssociations().stream()
                .map(f -> new ProviderFacilityDto(
                        f.getFacility().getId(),
                        f.getFacility().getName(),
                        f.getRelationshipType(),
                        f.getConsultationFee(),
                        f.getCurrency(),
                        f.isActive()
                ))
                .toList();

        return new ProviderSearchResultDto(
                profile.getId(),
                profile.getUserId(),
                profile.getProfessionalName(),
                profile.getProfessionalTitle(),
                profile.getYearsOfExperience(),
                profile.getBiography(),
                profile.getLanguagesSpoken(),
                profile.getVerificationStatus(),
                specialties,
                facilities
        );
    }
}
