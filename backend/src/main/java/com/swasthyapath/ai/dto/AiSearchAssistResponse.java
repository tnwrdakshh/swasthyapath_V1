package com.swasthyapath.ai.dto;

import com.swasthyapath.discovery.dto.ProviderSearchResultDto;
import java.util.List;
import java.util.Map;

public record AiSearchAssistResponse(
        boolean aiGenerated,
        String aiStatus,
        boolean emergencyDetected,
        String emergencyGuidance,
        String explanation,
        String disclaimer,
        Map<String, String> appliedFilters,
        List<ProviderSearchResultDto> providers
) {}
