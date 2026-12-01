package com.swasthyapath.clinic.service;

import com.swasthyapath.clinic.dto.FacilityProviderAssociationRequest;
import com.swasthyapath.clinic.dto.FacilityProviderResponse;
import com.swasthyapath.clinic.dto.FacilityRequest;
import com.swasthyapath.clinic.dto.FacilityResponse;
import com.swasthyapath.clinic.dto.FacilityVerificationRequest;
import com.swasthyapath.clinic.entity.FacilityType;
import com.swasthyapath.clinic.entity.HealthcareFacility;
import com.swasthyapath.clinic.repository.HealthcareFacilityRepository;
import com.swasthyapath.common.audit.AuditService;
import com.swasthyapath.common.domain.VerificationStatus;
import com.swasthyapath.common.exception.ConflictException;
import com.swasthyapath.common.exception.ForbiddenException;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.provider.entity.ProviderFacility;
import com.swasthyapath.provider.entity.ProviderProfile;
import com.swasthyapath.provider.repository.ProviderFacilityRepository;
import com.swasthyapath.provider.repository.ProviderProfileRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FacilityService {

    private static final Logger log = LoggerFactory.getLogger(FacilityService.class);

    private final HealthcareFacilityRepository facilityRepository;
    private final ProviderFacilityRepository providerFacilityRepository;
    private final ProviderProfileRepository providerProfileRepository;
    private final AuditService auditService;

    public FacilityService(HealthcareFacilityRepository facilityRepository,
                           ProviderFacilityRepository providerFacilityRepository,
                           ProviderProfileRepository providerProfileRepository,
                           AuditService auditService) {
        this.facilityRepository = facilityRepository;
        this.providerFacilityRepository = providerFacilityRepository;
        this.providerProfileRepository = providerProfileRepository;
        this.auditService = auditService;
    }

    @Transactional
    public FacilityResponse createFacility(FacilityRequest request, UUID creatorUserId) {
        HealthcareFacility facility = new HealthcareFacility();
        mapRequestToEntity(request, facility);
        facility.setVerificationStatus(VerificationStatus.PENDING);
        facility.setCreatedByUserId(creatorUserId);

        HealthcareFacility saved = facilityRepository.save(facility);

        auditService.recordEvent("FACILITY_CREATED", creatorUserId.toString(), "FACILITY_ADMIN",
                "FACILITY", saved.getId().toString(), "Created facility: " + saved.getName());
        log.info("Created healthcare facility id={} by userId={}", saved.getId(), creatorUserId);

        return FacilityResponse.from(saved);
    }

    @Transactional
    public FacilityResponse updateFacility(UUID facilityId, FacilityRequest request, UUID actorUserId, boolean isPlatformAdmin) {
        HealthcareFacility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResourceNotFoundException("HealthcareFacility", "id", facilityId));

        if (!isPlatformAdmin && !facility.getCreatedByUserId().equals(actorUserId)) {
            throw new ForbiddenException("You do not have permission to modify this healthcare facility.");
        }

        mapRequestToEntity(request, facility);
        HealthcareFacility updated = facilityRepository.save(facility);

        auditService.recordEvent("FACILITY_UPDATED", actorUserId.toString(),
                isPlatformAdmin ? "PLATFORM_ADMIN" : "FACILITY_ADMIN",
                "FACILITY", updated.getId().toString(), "Updated facility profile");

        return FacilityResponse.from(updated);
    }

    @Transactional
    public FacilityResponse verifyFacility(UUID facilityId, FacilityVerificationRequest request, UUID adminUserId) {
        HealthcareFacility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResourceNotFoundException("HealthcareFacility", "id", facilityId));

        VerificationStatus previousStatus = facility.getVerificationStatus();
        facility.setVerificationStatus(request.verificationStatus());
        HealthcareFacility updated = facilityRepository.save(facility);

        auditService.recordEvent("FACILITY_VERIFICATION_UPDATED", adminUserId.toString(), "PLATFORM_ADMIN",
                "FACILITY", updated.getId().toString(),
                String.format("Verification changed from %s to %s. Notes: %s",
                        previousStatus, request.verificationStatus(), request.notes()));

        log.info("Facility verification updated: facilityId={}, status={} by adminId={}",
                facilityId, request.verificationStatus(), adminUserId);

        return FacilityResponse.from(updated);
    }

    @Transactional(readOnly = true)
    public FacilityResponse getFacilityById(UUID facilityId) {
        HealthcareFacility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResourceNotFoundException("HealthcareFacility", "id", facilityId));
        return FacilityResponse.from(facility);
    }

    @Transactional(readOnly = true)
    public Page<FacilityResponse> searchFacilities(String city,
                                                   String state,
                                                   FacilityType facilityType,
                                                   VerificationStatus verificationStatus,
                                                   String query,
                                                   Pageable pageable) {
        Specification<HealthcareFacility> spec = (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(city)) {
                predicates.add(cb.equal(cb.lower(root.get("city")), city.trim().toLowerCase()));
            }
            if (StringUtils.hasText(state)) {
                predicates.add(cb.equal(cb.lower(root.get("state")), state.trim().toLowerCase()));
            }
            if (facilityType != null) {
                predicates.add(cb.equal(root.get("facilityType"), facilityType));
            }
            if (verificationStatus != null) {
                predicates.add(cb.equal(root.get("verificationStatus"), verificationStatus));
            }
            if (StringUtils.hasText(query)) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("addressLine")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return facilityRepository.findAll(spec, pageable).map(FacilityResponse::from);
    }

    @Transactional(readOnly = true)
    public List<FacilityResponse> getMyFacilities(UUID actorUserId, boolean isPlatformAdmin) {
        List<HealthcareFacility> facilities = isPlatformAdmin
                ? facilityRepository.findAll()
                : facilityRepository.findByCreatedByUserIdOrderByNameAsc(actorUserId);
        return facilities.stream().map(FacilityResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<FacilityProviderResponse> getFacilityProviders(UUID facilityId) {
        if (!facilityRepository.existsById(facilityId)) {
            throw new ResourceNotFoundException("HealthcareFacility", "id", facilityId);
        }
        return providerFacilityRepository.findByFacilityId(facilityId).stream()
                .map(pf -> new FacilityProviderResponse(
                        pf.getId(),
                        pf.getProvider().getId(),
                        pf.getProvider().getProfessionalName(),
                        pf.getProvider().getProfessionalTitle(),
                        pf.getProvider().getVerificationStatus(),
                        pf.getRelationshipType(),
                        pf.getConsultationFee(),
                        pf.getCurrency(),
                        pf.isActive()
                ))
                .toList();
    }

    @Transactional
    public FacilityProviderResponse associateProvider(UUID facilityId,
                                                      FacilityProviderAssociationRequest request,
                                                      UUID actorUserId,
                                                      boolean isPlatformAdmin) {
        HealthcareFacility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResourceNotFoundException("HealthcareFacility", "id", facilityId));
        if (!isPlatformAdmin && !facility.getCreatedByUserId().equals(actorUserId)) {
            throw new ForbiddenException("You do not have permission to manage providers for this facility.");
        }

        if (providerFacilityRepository.existsByProviderIdAndFacilityId(request.providerId(), facilityId)) {
            throw new ConflictException("Provider is already associated with this facility.");
        }

        ProviderProfile provider = providerProfileRepository.findById(request.providerId())
                .orElseThrow(() -> new ResourceNotFoundException("ProviderProfile", "id", request.providerId()));

        ProviderFacility pf = new ProviderFacility();
        pf.setProvider(provider);
        pf.setFacility(facility);
        pf.setRelationshipType(request.relationshipType().trim());
        pf.setConsultationFee(request.consultationFee());
        if (StringUtils.hasText(request.currency())) {
            pf.setCurrency(request.currency().trim().toUpperCase());
        }
        pf.setActive(request.active());

        ProviderFacility saved = providerFacilityRepository.save(pf);

        auditService.recordEvent("FACILITY_PROVIDER_ASSOCIATED", actorUserId.toString(),
                isPlatformAdmin ? "PLATFORM_ADMIN" : "FACILITY_ADMIN",
                "FACILITY", facilityId.toString(),
                "Associated provider " + provider.getId() + " (" + request.relationshipType() + ")");

        return new FacilityProviderResponse(
                saved.getId(),
                provider.getId(),
                provider.getProfessionalName(),
                provider.getProfessionalTitle(),
                provider.getVerificationStatus(),
                saved.getRelationshipType(),
                saved.getConsultationFee(),
                saved.getCurrency(),
                saved.isActive()
        );
    }

    @Transactional
    public void removeProviderAssociation(UUID facilityId, UUID providerId, UUID actorUserId, boolean isPlatformAdmin) {
        HealthcareFacility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResourceNotFoundException("HealthcareFacility", "id", facilityId));
        if (!isPlatformAdmin && !facility.getCreatedByUserId().equals(actorUserId)) {
            throw new ForbiddenException("You do not have permission to manage providers for this facility.");
        }
        if (!providerFacilityRepository.existsByProviderIdAndFacilityId(providerId, facilityId)) {
            throw new ResourceNotFoundException("Provider association not found for facility");
        }
        providerFacilityRepository.deleteByProviderIdAndFacilityId(providerId, facilityId);

        auditService.recordEvent("FACILITY_PROVIDER_REMOVED", actorUserId.toString(),
                isPlatformAdmin ? "PLATFORM_ADMIN" : "FACILITY_ADMIN",
                "FACILITY", facilityId.toString(),
                "Removed provider association " + providerId);
    }

    private void mapRequestToEntity(FacilityRequest request, HealthcareFacility facility) {
        facility.setName(request.name().trim());
        facility.setFacilityType(request.facilityType());
        facility.setAddressLine(request.addressLine().trim());
        facility.setCity(request.city().trim());
        facility.setState(request.state().trim());
        facility.setPostalCode(StringUtils.hasText(request.postalCode()) ? request.postalCode().trim() : null);
        facility.setLatitude(request.latitude());
        facility.setLongitude(request.longitude());
        facility.setPhone(StringUtils.hasText(request.phone()) ? request.phone().trim() : null);
        facility.setEmail(StringUtils.hasText(request.email()) ? request.email().trim().toLowerCase() : null);
        facility.setOperatingHours(StringUtils.hasText(request.operatingHours()) ? request.operatingHours().trim() : null);
        facility.setAccessibilityInfo(request.accessibilityInfo());
    }
}
