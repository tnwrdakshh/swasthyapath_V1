package com.swasthyapath.ai.dto;

import java.util.List;

public record AiSpecialtyExplainResponse(
        String specialtyName,
        String specialtySlug,
        String officialDescription,
        boolean aiGenerated,
        String aiStatus,
        String plainLanguageSummary,
        List<String> commonReasonsToVisit,
        String disclaimer
) {}
