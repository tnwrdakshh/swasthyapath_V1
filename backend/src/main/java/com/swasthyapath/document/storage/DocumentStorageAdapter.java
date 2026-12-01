package com.swasthyapath.document.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * Storage abstraction allowing local filesystem storage in development
 * and pluggable encrypted object storage (e.g., S3/GCS) in production.
 */
public interface DocumentStorageAdapter {

    String store(UUID patientId, UUID documentId, MultipartFile file);

    Resource load(String storageKey);

    void delete(String storageKey);
}
