package com.swasthyapath.document.dto;

import com.swasthyapath.document.entity.DocumentCategory;
import com.swasthyapath.document.entity.PatientDocument;
import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        UUID patientId,
        UUID appointmentId,
        String title,
        DocumentCategory category,
        String originalFilename,
        String contentType,
        long fileSizeBytes,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
    public static DocumentResponse from(PatientDocument doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getPatientId(),
                doc.getAppointmentId(),
                doc.getTitle(),
                doc.getCategory(),
                doc.getOriginalFilename(),
                doc.getContentType(),
                doc.getFileSizeBytes(),
                doc.getNotes(),
                doc.getCreatedAt(),
                doc.getUpdatedAt()
        );
    }
}
