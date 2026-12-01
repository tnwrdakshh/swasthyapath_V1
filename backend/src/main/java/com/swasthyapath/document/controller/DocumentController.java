package com.swasthyapath.document.controller;

import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.document.dto.DocumentResponse;
import com.swasthyapath.document.entity.DocumentCategory;
import com.swasthyapath.document.service.DocumentService;
import com.swasthyapath.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
@Tag(name = "Documents", description = "Controlled patient document metadata, upload, retrieval, and deletion")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Upload a patient document")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadDocument(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "category", defaultValue = "OTHER") DocumentCategory category,
            @RequestParam(value = "appointmentId", required = false) UUID appointmentId,
            @RequestParam(value = "notes", required = false) String notes
    ) {
        DocumentResponse response = documentService.uploadDocument(
                principal.getId(), file, title, category, appointmentId, notes);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "List authenticated patient's documents")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> listMyDocuments(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) DocumentCategory category
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                documentService.listMyDocuments(principal.getId(), category)));
    }

    @GetMapping("/{documentId}")
    @Operation(summary = "Get document metadata by ID (owner-restricted)")
    public ResponseEntity<ApiResponse<DocumentResponse>> getDocumentMetadata(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                documentService.getDocumentMetadata(documentId, principal)));
    }

    @GetMapping("/{documentId}/download")
    @Operation(summary = "Download document binary (owner-restricted, authenticated)")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        DocumentService.LoadedDocument loaded = documentService.downloadDocument(documentId, principal);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(loaded.metadata().getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + loaded.metadata().getOriginalFilename().replace("\"", "") + "\"")
                .body(loaded.resource());
    }

    @DeleteMapping("/{documentId}")
    @Operation(summary = "Delete document according to retention policy (owner-restricted)")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        documentService.deleteDocument(documentId, principal);
        return ResponseEntity.ok(ApiResponse.success("Document deleted successfully", null));
    }
}
