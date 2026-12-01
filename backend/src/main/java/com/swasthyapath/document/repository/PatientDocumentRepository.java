package com.swasthyapath.document.repository;

import com.swasthyapath.document.entity.DocumentCategory;
import com.swasthyapath.document.entity.PatientDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PatientDocumentRepository extends JpaRepository<PatientDocument, UUID> {
    List<PatientDocument> findByPatientIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID patientId);
    List<PatientDocument> findByPatientIdAndCategoryAndDeletedAtIsNullOrderByCreatedAtDesc(UUID patientId, DocumentCategory category);
    Optional<PatientDocument> findByIdAndDeletedAtIsNull(UUID id);
}
