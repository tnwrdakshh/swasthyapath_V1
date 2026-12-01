package com.swasthyapath.discovery.controller;

import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.common.domain.VerificationStatus;
import com.swasthyapath.discovery.dto.ProviderSearchCriteria;
import com.swasthyapath.discovery.dto.ProviderSearchResultDto;
import com.swasthyapath.discovery.service.DiscoveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/discovery")
@Tag(name = "Discovery", description = "Non-sponsored provider and facility search endpoints")
public class DiscoveryController {

    private final DiscoveryService discoveryService;

    public DiscoveryController(DiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @GetMapping("/providers")
    @Operation(summary = "Search healthcare providers by specialty, location, facility, or query")
    public ResponseEntity<ApiResponse<Page<ProviderSearchResultDto>>> searchProviders(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) UUID specialtyId,
            @RequestParam(required = false) String specialtySlug,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) UUID facilityId,
            @RequestParam(required = false) VerificationStatus verificationStatus,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        ProviderSearchCriteria criteria = new ProviderSearchCriteria(
                query,
                specialtyId,
                specialtySlug,
                city,
                state,
                facilityId,
                verificationStatus,
                minExperience,
                page,
                size
        );

        Page<ProviderSearchResultDto> results = discoveryService.searchProviders(criteria);
        return ResponseEntity.ok(ApiResponse.success(results));
    }
}
