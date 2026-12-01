package com.swasthyapath.ai.dto;

import java.util.List;

public record AiPlatformHelpResponse(
        String topic,
        List<String> guidanceSteps,
        String disclaimer
) {}
