package com.swasthyapath.provider.controller;

import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.provider.dto.SpecialtyResponse;
import com.swasthyapath.provider.service.SpecialtyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/specialties")
@Tag(name = "Specialties", description = "Medical specialties catalog endpoints")
public class SpecialtyController {

    private final SpecialtyService specialtyService;

    public SpecialtyController(SpecialtyService specialtyService) {
        this.specialtyService = specialtyService;
    }

    @GetMapping
    @Operation(summary = "List all medical specialties")
    public ResponseEntity<ApiResponse<List<SpecialtyResponse>>> getAllSpecialties() {
        List<SpecialtyResponse> specialties = specialtyService.getAllSpecialties();
        return ResponseEntity.ok(ApiResponse.success(specialties));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get specialty by ID")
    public ResponseEntity<ApiResponse<SpecialtyResponse>> getSpecialtyById(@PathVariable UUID id) {
        SpecialtyResponse response = specialtyService.getSpecialtyById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get specialty by slug")
    public ResponseEntity<ApiResponse<SpecialtyResponse>> getSpecialtyBySlug(@PathVariable String slug) {
        SpecialtyResponse response = specialtyService.getSpecialtyBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
