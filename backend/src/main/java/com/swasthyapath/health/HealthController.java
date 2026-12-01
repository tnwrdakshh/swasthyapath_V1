package com.swasthyapath.health;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "System operational and health check endpoints")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final String applicationName;
    private final String activeProfile;

    public HealthController(
            @Value("${spring.application.name:swasthyapath-backend}") String applicationName,
            Environment environment) {
        this.applicationName = applicationName;
        String[] profiles = environment.getActiveProfiles();
        this.activeProfile = profiles.length > 0 ? String.join(",", profiles) : "default";
    }

    @GetMapping
    @Operation(summary = "Check backend service health", description = "Returns operational status, application name, version, and active environment profile.")
    public ResponseEntity<HealthResponse> checkHealth() {
        log.debug("Health check requested for application {}", applicationName);
        HealthResponse response = new HealthResponse(
                "UP",
                applicationName,
                "1.0.0",
                activeProfile,
                Instant.now()
        );
        return ResponseEntity.ok(response);
    }
}
