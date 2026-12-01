package com.swasthyapath.health;

import java.time.Instant;

public record HealthResponse(
        String status,
        String application,
        String version,
        String environment,
        Instant timestamp
) {}
