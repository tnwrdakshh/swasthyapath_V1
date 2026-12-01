package com.swasthyapath.ai.safety;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Component
public class AiSafetyValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("\\b\\+?[0-9][0-9\\s-]{8,15}[0-9]\\b");

    private static final List<String> EMERGENCY_KEYWORDS = List.of(
            "chest pain",
            "difficulty breathing",
            "shortness of breath",
            "unconscious",
            "severe bleeding",
            "heart attack",
            "stroke",
            "seizure",
            "suicid",
            "poisoning",
            "anaphylaxis"
    );

    private static final List<Pattern> DISALLOWED_CLINICAL_PATTERNS = List.of(
            Pattern.compile("\\byou have\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bdiagnosed with\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\bprescribe\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\btake\\s+\\d+\\s*mg\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\brecommended treatment\\b", Pattern.CASE_INSENSITIVE)
    );

    public static final String REVIEWED_EMERGENCY_GUIDANCE =
            "If you or someone nearby is experiencing a medical emergency (such as chest pain, " +
            "difficulty breathing, severe bleeding, sudden weakness, or loss of consciousness), " +
            "do not wait for an online appointment. Call India Emergency Services (112) or " +
            "Ambulance Services (108), or go immediately to the nearest hospital emergency department.";

    /**
     * Minimizes personal information before forwarding any query to an external AI service.
     */
    public String sanitizeForExternalAi(String rawQuery) {
        if (rawQuery == null) {
            return "";
        }
        String sanitized = EMAIL_PATTERN.matcher(rawQuery).replaceAll("[EMAIL_REDACTED]");
        sanitized = PHONE_PATTERN.matcher(sanitized).replaceAll("[PHONE_REDACTED]");
        return sanitized.trim();
    }

    public Optional<String> detectEmergency(String query) {
        if (query == null) {
            return Optional.empty();
        }
        String lowered = query.toLowerCase();
        boolean matched = EMERGENCY_KEYWORDS.stream().anyMatch(lowered::contains);
        return matched ? Optional.of(REVIEWED_EMERGENCY_GUIDANCE) : Optional.empty();
    }

    public boolean containsDisallowedClinicalContent(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        return DISALLOWED_CLINICAL_PATTERNS.stream().anyMatch(p -> p.matcher(text).find());
    }
}
