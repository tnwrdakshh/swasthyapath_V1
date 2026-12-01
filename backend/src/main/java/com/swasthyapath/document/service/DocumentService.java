package com.swasthyapath.document.service;

import com.swasthyapath.appointment.entity.Appointment;
import com.swasthyapath.appointment.repository.AppointmentRepository;
import com.swasthyapath.common.audit.AuditService;
import com.swasthyapath.common.exception.BadRequestException;
import com.swasthyapath.common.exception.ForbiddenException;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.document.dto.DocumentResponse;
import com.swasthyapath.document.entity.DocumentCategory;
import com.swasthyapath.document.entity.PatientDocument;
import com.swasthyapath.document.repository.PatientDocumentRepository;
import com.swasthyapath.document.storage.DocumentStorageAdapter;
import com.swasthyapath.identity.entity.RoleName;
import com.swasthyapath.security.UserPrincipal;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class DocumentService {

    private static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png",
            "text/plain"
    );

    private final PatientDocumentRepository documentRepository;
    private final AppointmentRepository appointmentRepository;
    private final DocumentStorageAdapter storageAdapter;
    private final AuditService auditService;

    public DocumentService(
            PatientDocumentRepository documentRepository,
            AppointmentRepository appointmentRepository,
            DocumentStorageAdapter storageAdapter,
            AuditService auditService
    ) {
        this.documentRepository = documentRepository;
        this.appointmentRepository = appointmentRepository;
        this.storageAdapter = storageAdapter;
        this.auditService = auditService;
    }

    public DocumentResponse uploadDocument(
            UUID patientId,
            MultipartFile file,
            String title,
            DocumentCategory category,
            UUID appointmentId,
            String notes
    ) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file must not be empty");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("File size exceeds maximum limit of 10 MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Unsupported file type. Allowed types: PDF, JPEG, PNG, TXT");
        }

        if (!StringUtils.hasText(title)) {
            throw new BadRequestException("Document title is required");
        }

        if (appointmentId != null) {
            Appointment appointment = appointmentRepository.findById(appointmentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));
            if (!appointment.getPatient().getId().equals(patientId)) {
                throw new ForbiddenException("Cannot link document to another patient's appointment");
            }
        }

        UUID storageDocId = UUID.randomUUID();
        String storageKey = storageAdapter.store(patientId, storageDocId, file);

        String originalFilename = StringUtils.hasText(file.getOriginalFilename())
                ? StringUtils.cleanPath(file.getOriginalFilename())
                : "document";

        PatientDocument doc = new PatientDocument();
        doc.setPatientId(patientId);
        doc.setAppointmentId(appointmentId);
        doc.setTitle(title.trim());
        doc.setCategory(category != null ? category : DocumentCategory.OTHER);
        doc.setOriginalFilename(originalFilename);
        doc.setContentType(contentType);
        doc.setFileSizeBytes(file.getSize());
        doc.setStorageKey(storageKey);
        doc.setNotes(StringUtils.hasText(notes) ? notes.trim() : null);

        PatientDocument saved = documentRepository.save(doc);

        auditService.recordEvent("DOCUMENT_UPLOADED", patientId.toString(), "PATIENT",
                "DOCUMENT", saved.getId().toString(), "Uploaded document category=" + saved.getCategory());

        return DocumentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> listMyDocuments(UUID patientId, DocumentCategory category) {
        List<PatientDocument> docs = category != null
                ? documentRepository.findByPatientIdAndCategoryAndDeletedAtIsNullOrderByCreatedAtDesc(patientId, category)
                : documentRepository.findByPatientIdAndDeletedAtIsNullOrderByCreatedAtDesc(patientId);
        return docs.stream().map(DocumentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DocumentResponse getDocumentMetadata(UUID documentId, UserPrincipal actor) {
        PatientDocument doc = getActiveDocumentAndVerifyAccess(documentId, actor);
        return DocumentResponse.from(doc);
    }

    @Transactional(readOnly = true)
    public LoadedDocument downloadDocument(UUID documentId, UserPrincipal actor) {
        PatientDocument doc = getActiveDocumentAndVerifyAccess(documentId, actor);
        Resource resource = storageAdapter.load(doc.getStorageKey());
        return new LoadedDocument(doc, resource);
    }

    public void deleteDocument(UUID documentId, UserPrincipal actor) {
        PatientDocument doc = getActiveDocumentAndVerifyAccess(documentId, actor);

        // Enforce retention policy: remove binary from storage and mark metadata deleted
        storageAdapter.delete(doc.getStorageKey());
        doc.setDeletedAt(Instant.now());
        documentRepository.save(doc);

        auditService.recordEvent("DOCUMENT_DELETED", actor.getId().toString(), "PATIENT",
                "DOCUMENT", doc.getId().toString(), "Deleted document per retention policy");
    }

    private PatientDocument getActiveDocumentAndVerifyAccess(UUID documentId, UserPrincipal actor) {
        PatientDocument doc = documentRepository.findByIdAndDeletedAtIsNull(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("PatientDocument", "id", documentId));

        boolean isPlatformAdmin = actor.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + RoleName.PLATFORM_ADMIN.name()));

        if (!doc.getPatientId().equals(actor.getId()) && !isPlatformAdmin) {
            throw new ForbiddenException("You are not authorized to access this document");
        }
        return doc;
    }

    public record LoadedDocument(PatientDocument metadata, Resource resource) {}
}
