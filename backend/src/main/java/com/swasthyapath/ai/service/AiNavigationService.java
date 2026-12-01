package com.swasthyapath.ai.service;

import com.swasthyapath.ai.client.AiServiceClient;
import com.swasthyapath.ai.client.ExternalAiContracts;
import com.swasthyapath.ai.config.AiServiceProperties;
import com.swasthyapath.ai.dto.*;
import com.swasthyapath.ai.safety.AiSafetyValidator;
import com.swasthyapath.common.domain.VerificationStatus;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.discovery.dto.ProviderSearchCriteria;
import com.swasthyapath.discovery.dto.ProviderSearchResultDto;
import com.swasthyapath.discovery.service.DiscoveryService;
import com.swasthyapath.provider.entity.Specialty;
import com.swasthyapath.provider.repository.SpecialtyRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class AiNavigationService {

    private static final String DEFAULT_DISCLAIMER =
            "AI-assisted navigation is for healthcare service discovery only and does not constitute medical advice, diagnosis, or treatment.";

    private final AiServiceProperties properties;
    private final AiServiceClient aiServiceClient;
    private final AiSafetyValidator safetyValidator;
    private final SpecialtyRepository specialtyRepository;
    private final DiscoveryService discoveryService;

    public AiNavigationService(
            AiServiceProperties properties,
            AiServiceClient aiServiceClient,
            AiSafetyValidator safetyValidator,
            SpecialtyRepository specialtyRepository,
            DiscoveryService discoveryService
    ) {
        this.properties = properties;
        this.aiServiceClient = aiServiceClient;
        this.safetyValidator = safetyValidator;
        this.specialtyRepository = specialtyRepository;
        this.discoveryService = discoveryService;
    }

    public Map<String, Object> getStatus() {
        boolean configured = properties.hasCredentialsConfigured();
        boolean reachable = configured && aiServiceClient.isAvailable();
        return Map.of(
                "enabled", properties.isEnabled(),
                "configured", configured,
                "reachable", reachable,
                "fallbackMode", !reachable
        );
    }

    public AiSearchAssistResponse assistSearch(AiSearchAssistRequest request) {
        Optional<String> emergency = safetyValidator.detectEmergency(request.query());
        if (emergency.isPresent()) {
            return new AiSearchAssistResponse(
                    false,
                    "EMERGENCY_GUIDANCE_TRIGGERED",
                    true,
                    emergency.get(),
                    "Urgent symptoms were mentioned. Please seek immediate emergency medical care.",
                    DEFAULT_DISCLAIMER,
                    Map.of(),
                    List.of()
            );
        }

        List<Specialty> allSpecialties = specialtyRepository.findAllByOrderByNameAsc();
        List<String> knownSlugs = allSpecialties.stream().map(Specialty::getSlug).toList();

        String sanitizedQuery = safetyValidator.sanitizeForExternalAi(request.query());
        String resolvedSpecialtySlug = null;
        String resolvedCity = StringUtils.hasText(request.city()) ? request.city().trim() : null;
        String resolvedKeywords = null;
        String explanation;
        String aiStatus;
        boolean aiGenerated = false;

        if (!properties.hasCredentialsConfigured()) {
            aiStatus = "DISABLED_BACKEND_FALLBACK";
            resolvedSpecialtySlug = matchSpecialtyFromDatabase(request.query(), allSpecialties);
            resolvedKeywords = resolvedSpecialtySlug == null ? sanitizedQuery : null;
            explanation = "External AI service is not configured. Showing verified backend search results.";
        } else {
            Optional<ExternalAiContracts.SearchStructureResponse> aiResp = aiServiceClient.structureSearch(
                    new ExternalAiContracts.SearchStructureRequest(sanitizedQuery, knownSlugs));

            if (aiResp.isPresent() && isValidSearchStructure(aiResp.get(), knownSlugs)) {
                ExternalAiContracts.SearchStructureResponse structured = aiResp.get();
                aiGenerated = true;
                aiStatus = "AI_ASSISTED";
                resolvedSpecialtySlug = structured.suggestedSpecialtySlug();
                if (!StringUtils.hasText(resolvedCity) && StringUtils.hasText(structured.suggestedCity())) {
                    resolvedCity = structured.suggestedCity().trim();
                }
                resolvedKeywords = structured.structuredKeywords();
                explanation = StringUtils.hasText(structured.explanation())
                        ? structured.explanation()
                        : "AI-assisted navigation filters applied against verified backend records.";
            } else {
                aiStatus = aiResp.isPresent() ? "INVALID_AI_RESPONSE_FALLBACK" : "AI_UNAVAILABLE_FALLBACK";
                resolvedSpecialtySlug = matchSpecialtyFromDatabase(request.query(), allSpecialties);
                resolvedKeywords = resolvedSpecialtySlug == null ? sanitizedQuery : null;
                explanation = "AI assistance was unavailable or rejected by safety validation. Showing verified backend search results.";
            }
        }

        ProviderSearchCriteria criteria = new ProviderSearchCriteria(
                resolvedKeywords,
                null,
                resolvedSpecialtySlug,
                resolvedCity,
                null,
                null,
                VerificationStatus.VERIFIED,
                null,
                0,
                10
        );
        Page<ProviderSearchResultDto> results = discoveryService.searchProviders(criteria);

        Map<String, String> appliedFilters = new LinkedHashMap<>();
        if (StringUtils.hasText(resolvedSpecialtySlug)) {
            appliedFilters.put("specialtySlug", resolvedSpecialtySlug);
        }
        if (StringUtils.hasText(resolvedCity)) {
            appliedFilters.put("city", resolvedCity);
        }
        if (StringUtils.hasText(resolvedKeywords)) {
            appliedFilters.put("query", resolvedKeywords);
        }
        appliedFilters.put("verificationStatus", VerificationStatus.VERIFIED.name());

        return new AiSearchAssistResponse(
                aiGenerated,
                aiStatus,
                false,
                null,
                explanation,
                DEFAULT_DISCLAIMER,
                appliedFilters,
                results.getContent()
        );
    }

    public AiSpecialtyExplainResponse explainSpecialty(AiSpecialtyExplainRequest request) {
        Specialty specialty = specialtyRepository.findBySlugIgnoreCase(request.specialtySlug().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Specialty", "slug", request.specialtySlug()));

        if (!properties.hasCredentialsConfigured()) {
            return new AiSpecialtyExplainResponse(
                    specialty.getName(),
                    specialty.getSlug(),
                    specialty.getDescription(),
                    false,
                    "DISABLED_BACKEND_FALLBACK",
                    specialty.getDescription(),
                    List.of("Consultations related to " + specialty.getName()),
                    DEFAULT_DISCLAIMER
            );
        }

        Optional<ExternalAiContracts.SpecialtyExplainResponse> aiResp = aiServiceClient.explainSpecialty(
                new ExternalAiContracts.SpecialtyExplainRequest(specialty.getName(), specialty.getDescription()));

        if (aiResp.isPresent() && !safetyValidator.containsDisallowedClinicalContent(aiResp.get().plainLanguageSummary())) {
            ExternalAiContracts.SpecialtyExplainResponse resp = aiResp.get();
            return new AiSpecialtyExplainResponse(
                    specialty.getName(),
                    specialty.getSlug(),
                    specialty.getDescription(),
                    true,
                    "AI_ASSISTED",
                    resp.plainLanguageSummary(),
                    resp.commonReasonsToVisit() != null ? resp.commonReasonsToVisit() : List.of(),
                    StringUtils.hasText(resp.disclaimer()) ? resp.disclaimer() : DEFAULT_DISCLAIMER
            );
        }

        return new AiSpecialtyExplainResponse(
                specialty.getName(),
                specialty.getSlug(),
                specialty.getDescription(),
                false,
                aiResp.isPresent() ? "INVALID_AI_RESPONSE_FALLBACK" : "AI_UNAVAILABLE_FALLBACK",
                specialty.getDescription(),
                List.of("General evaluation and follow-up within " + specialty.getName()),
                DEFAULT_DISCLAIMER
        );
    }

    public AiPlatformHelpResponse platformHelp(AiPlatformHelpRequest request) {
        String q = request.question().toLowerCase();
        if (q.contains("cancel")) {
            return new AiPlatformHelpResponse(
                    "Cancelling an Appointment",
                    List.of(
                            "Sign in to your Patient account and open 'My Appointments'.",
                            "Locate the CONFIRMED or PENDING appointment and click 'Cancel Appointment'.",
                            "Provide a brief cancellation reason and confirm. The slot is automatically released."
                    ),
                    DEFAULT_DISCLAIMER
            );
        }
        if (q.contains("document") || q.contains("upload") || q.contains("report")) {
            return new AiPlatformHelpResponse(
                    "Managing Patient Documents",
                    List.of(
                            "Signed-in patients can upload PDF, JPEG, PNG, or TXT records (up to 10 MB) via the Documents API.",
                            "Documents are stored privately and never exposed through public URLs.",
                            "You can delete your uploaded documents at any time."
                    ),
                    DEFAULT_DISCLAIMER
            );
        }
        if (q.contains("status") || q.contains("pending") || q.contains("confirmed")) {
            return new AiPlatformHelpResponse(
                    "Understanding Appointment Statuses",
                    List.of(
                            "CONFIRMED: Your slot is reserved with the verified provider.",
                            "PENDING: Awaiting confirmation according to facility policy.",
                            "CANCELLED / REJECTED: The appointment is inactive and the slot is released.",
                            "COMPLETED / NO_SHOW: Recorded after the scheduled consultation time."
                    ),
                    DEFAULT_DISCLAIMER
            );
        }
        return new AiPlatformHelpResponse(
                "Booking an Appointment on SwasthyaPath",
                List.of(
                        "Use 'Specialties' or 'Find Providers' to discover verified healthcare professionals.",
                        "Open a provider's profile to check their verification badge, qualifications, and affiliated clinics.",
                        "Select a clinic and date to view real-time available slots, then sign in to confirm your booking."
                ),
                DEFAULT_DISCLAIMER
        );
    }

    private boolean isValidSearchStructure(ExternalAiContracts.SearchStructureResponse resp, List<String> knownSlugs) {
        if (resp == null) {
            return false;
        }
        if (StringUtils.hasText(resp.suggestedSpecialtySlug()) && !knownSlugs.contains(resp.suggestedSpecialtySlug())) {
            return false;
        }
        return !safetyValidator.containsDisallowedClinicalContent(resp.explanation());
    }

    private String matchSpecialtyFromDatabase(String query, List<Specialty> specialties) {
        if (!StringUtils.hasText(query)) {
            return null;
        }
        String lowered = query.toLowerCase();
        for (Specialty s : specialties) {
            if (lowered.contains(s.getName().toLowerCase()) || lowered.contains(s.getSlug().toLowerCase())) {
                return s.getSlug();
            }
        }
        return null;
    }
}
