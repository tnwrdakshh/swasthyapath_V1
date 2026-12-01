package com.swasthyapath.ai.client;

import java.util.List;

public final class ExternalAiContracts {

    private ExternalAiContracts() {}

    public record SearchStructureRequest(String sanitizedQuery, List<String> knownSpecialtySlugs) {}

    public record SearchStructureResponse(
            String suggestedSpecialtySlug,
            String suggestedCity,
            String structuredKeywords,
            String explanation,
            String disclaimer
    ) {}

    public record SpecialtyExplainRequest(String specialtyName, String specialtyDescription) {}

    public record SpecialtyExplainResponse(
            String plainLanguageSummary,
            List<String> commonReasonsToVisit,
            String disclaimer
    ) {}
}
