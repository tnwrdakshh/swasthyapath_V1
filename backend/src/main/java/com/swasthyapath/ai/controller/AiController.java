package com.swasthyapath.ai.controller;

import com.swasthyapath.ai.dto.*;
import com.swasthyapath.ai.service.AiNavigationService;
import com.swasthyapath.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI Assistance", description = "Constrained healthcare navigation and specialty explanation endpoints")
public class AiController {

    private final AiNavigationService aiNavigationService;

    public AiController(AiNavigationService aiNavigationService) {
        this.aiNavigationService = aiNavigationService;
    }

    @GetMapping("/status")
    @Operation(summary = "Check AI navigation service configuration and reachability")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatus() {
        return ResponseEntity.ok(ApiResponse.success(aiNavigationService.getStatus()));
    }

    @PostMapping("/search-assist")
    @Operation(summary = "Natural-language provider search assistance grounded in verified backend data")
    public ResponseEntity<ApiResponse<AiSearchAssistResponse>> assistSearch(
            @Valid @RequestBody AiSearchAssistRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(aiNavigationService.assistSearch(request)));
    }

    @PostMapping("/explain-specialty")
    @Operation(summary = "Plain-language explanation of a recognized clinical specialty")
    public ResponseEntity<ApiResponse<AiSpecialtyExplainResponse>> explainSpecialty(
            @Valid @RequestBody AiSpecialtyExplainRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(aiNavigationService.explainSpecialty(request)));
    }

    @PostMapping("/platform-help")
    @Operation(summary = "General platform usage assistance")
    public ResponseEntity<ApiResponse<AiPlatformHelpResponse>> platformHelp(
            @Valid @RequestBody AiPlatformHelpRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(aiNavigationService.platformHelp(request)));
    }
}
