package com.swasthyapath.provider.service;

import com.swasthyapath.clinic.entity.HealthcareFacility;
import com.swasthyapath.clinic.repository.HealthcareFacilityRepository;
import com.swasthyapath.common.domain.VerificationStatus;
import com.swasthyapath.common.exception.ConflictException;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.identity.entity.User;
import com.swasthyapath.identity.repository.UserRepository;
import com.swasthyapath.provider.dto.*;
import com.swasthyapath.provider.entity.*;
import com.swasthyapath.provider.repository.ProviderProfileRepository;
import com.swasthyapath.provider.repository.SpecialtyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProviderService {

    private final ProviderProfileRepository providerProfileRepository;
    private final UserRepository userRepository;
    private final SpecialtyRepository specialtyRepository;
    private final HealthcareFacilityRepository facilityRepository;

    public ProviderService(
            ProviderProfileRepository providerProfileRepository,
            UserRepository userRepository,
            SpecialtyRepository specialtyRepository,
            HealthcareFacilityRepository facilityRepository
    ) {
        this.providerProfileRepository = providerProfileRepository;
        this.userRepository = userRepository;
        this.specialtyRepository = specialtyRepository;
        this.facilityRepository = facilityRepository;
    }

    public ProviderProfileResponse createProfile(UUID userId, ProviderProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (providerProfileRepository.existsByUserId(userId)) {
            throw new ConflictException("Provider profile already exists for user: " + user.getEmail());
        }

        ProviderProfile profile = new ProviderProfile();
        profile.setUserId(userId);
        profile.setProfessionalName(request.professionalName());
        profile.setProfessionalTitle(request.professionalTitle());
        profile.setYearsOfExperience(request.yearsOfExperience());
        profile.setBiography(request.biography());
        profile.setLanguagesSpoken(request.languagesSpoken());
        profile.setVerificationStatus(VerificationStatus.PENDING);

        applySpecialties(profile, request.specialtyIds());
        applyQualifications(profile, request.qualifications());
        applyRegistration(profile, request.registration());
        applyFacilities(profile, request.facilityAssociations());

        ProviderProfile saved = providerProfileRepository.save(profile);
        return mapToResponse(saved);
    }

    public ProviderProfileResponse updateProfile(UUID userId, ProviderProfileRequest request) {
        ProviderProfile profile = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found for user ID: " + userId));

        profile.setProfessionalName(request.professionalName());
        profile.setProfessionalTitle(request.professionalTitle());
        profile.setYearsOfExperience(request.yearsOfExperience());
        profile.setBiography(request.biography());
        profile.setLanguagesSpoken(request.languagesSpoken());

        applySpecialties(profile, request.specialtyIds());
        applyQualifications(profile, request.qualifications());
        applyRegistration(profile, request.registration());
        applyFacilities(profile, request.facilityAssociations());

        ProviderProfile updated = providerProfileRepository.save(profile);
        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public ProviderProfileResponse getProfileByUserId(UUID userId) {
        ProviderProfile profile = providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found for user ID: " + userId));
        return mapToResponse(profile);
    }

    @Transactional(readOnly = true)
    public ProviderProfileResponse getProfileById(UUID id) {
        ProviderProfile profile = providerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found with ID: " + id));
        return mapToResponse(profile);
    }

    public ProviderProfileResponse updateVerificationStatus(UUID providerId, ProviderVerificationRequest request, UUID adminUserId) {
        ProviderProfile profile = providerProfileRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found with ID: " + providerId));

        profile.setVerificationStatus(request.status());
        profile.setVerificationNotes(request.verificationNotes());
        profile.setVerifiedByUserId(adminUserId);
        profile.setVerifiedAt(Instant.now());

        ProviderProfile updated = providerProfileRepository.save(profile);
        return mapToResponse(updated);
    }

    private void applySpecialties(ProviderProfile profile, Set<UUID> specialtyIds) {
        if (specialtyIds == null) {
            return;
        }
        Set<Specialty> specialties = new HashSet<>(specialtyRepository.findAllById(specialtyIds));
        profile.setSpecialties(specialties);
    }

    private void applyQualifications(ProviderProfile profile, List<QualificationDto> qualificationDtos) {
        if (qualificationDtos == null) {
            return;
        }
        profile.getQualifications().clear();
        for (QualificationDto dto : qualificationDtos) {
            Qualification q = new Qualification();
            q.setProvider(profile);
            q.setDegree(dto.degree());
            q.setInstitution(dto.institution());
            q.setCompletionYear(dto.completionYear());
            profile.getQualifications().add(q);
        }
    }

    private void applyRegistration(ProviderProfile profile, ProfessionalRegistrationDto regDto) {
        if (regDto == null) {
            return;
        }
        ProfessionalRegistration reg = profile.getRegistration();
        if (reg == null) {
            reg = new ProfessionalRegistration();
        }
        reg.setProvider(profile);
        reg.setRegistrationNumber(regDto.registrationNumber());
        reg.setMedicalCouncil(regDto.medicalCouncil());
        reg.setRegistrationYear(regDto.registrationYear());
        reg.setExpiryDate(regDto.expiryDate());
        profile.setRegistration(reg);
    }

    private void applyFacilities(ProviderProfile profile, List<ProviderFacilityDto> facilityDtos) {
        if (facilityDtos == null) {
            return;
        }
        profile.getFacilityAssociations().clear();
        for (ProviderFacilityDto dto : facilityDtos) {
            HealthcareFacility facility = facilityRepository.findById(dto.facilityId())
                    .orElseThrow(() -> new ResourceNotFoundException("Healthcare facility not found with ID: " + dto.facilityId()));

            ProviderFacility pf = new ProviderFacility();
            pf.setProvider(profile);
            pf.setFacility(facility);
            pf.setRelationshipType(dto.relationshipType());
            pf.setConsultationFee(dto.consultationFee());
            if (dto.currency() != null) {
                pf.setCurrency(dto.currency());
            }
            pf.setActive(dto.active());
            profile.getFacilityAssociations().add(pf);
        }
    }

    public ProviderProfileResponse mapToResponse(ProviderProfile profile) {
        Set<SpecialtyResponse> specialtyResponses = profile.getSpecialties().stream()
                .map(s -> new SpecialtyResponse(s.getId(), s.getName(), s.getSlug(), s.getDescription()))
                .collect(Collectors.toSet());

        List<QualificationDto> qualifications = profile.getQualifications().stream()
                .map(q -> new QualificationDto(q.getDegree(), q.getInstitution(), q.getCompletionYear()))
                .toList();

        ProfessionalRegistrationDto regDto = null;
        if (profile.getRegistration() != null) {
            ProfessionalRegistration r = profile.getRegistration();
            regDto = new ProfessionalRegistrationDto(
                    r.getRegistrationNumber(),
                    r.getMedicalCouncil(),
                    r.getRegistrationYear(),
                    r.getExpiryDate()
            );
        }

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

        return new ProviderProfileResponse(
                profile.getId(),
                profile.getUserId(),
                profile.getProfessionalName(),
                profile.getProfessionalTitle(),
                profile.getYearsOfExperience(),
                profile.getBiography(),
                profile.getLanguagesSpoken(),
                profile.getVerificationStatus(),
                profile.getVerificationNotes(),
                profile.getVerifiedAt(),
                profile.getVerifiedByUserId(),
                specialtyResponses,
                qualifications,
                regDto,
                facilities,
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
