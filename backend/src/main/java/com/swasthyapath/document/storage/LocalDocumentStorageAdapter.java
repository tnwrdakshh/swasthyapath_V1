package com.swasthyapath.document.storage;

import com.swasthyapath.common.exception.BadRequestException;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Component
public class LocalDocumentStorageAdapter implements DocumentStorageAdapter {

    private final Path rootLocation;

    public LocalDocumentStorageAdapter(
            @Value("${swasthyapath.storage.local-dir:./storage/documents}") String storageDir) {
        this.rootLocation = Paths.get(storageDir).toAbsolutePath().normalize();
    }

    @Override
    public String store(UUID patientId, UUID documentId, MultipartFile file) {
        try {
            Path patientDir = rootLocation.resolve(patientId.toString()).normalize();
            if (!patientDir.startsWith(rootLocation)) {
                throw new BadRequestException("Invalid storage path");
            }
            Files.createDirectories(patientDir);

            String storageKey = patientId + "/" + documentId + ".bin";
            Path targetFile = rootLocation.resolve(storageKey).normalize();
            if (!targetFile.startsWith(rootLocation)) {
                throw new BadRequestException("Cannot store file outside storage root");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
            return storageKey;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store document securely", ex);
        }
    }

    @Override
    public Resource load(String storageKey) {
        try {
            Path file = rootLocation.resolve(storageKey).normalize();
            if (!file.startsWith(rootLocation)) {
                throw new BadRequestException("Invalid document reference");
            }
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Document binary not found for key");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new IllegalStateException("Failed to resolve document reference", ex);
        }
    }

    @Override
    public void delete(String storageKey) {
        try {
            Path file = rootLocation.resolve(storageKey).normalize();
            if (file.startsWith(rootLocation)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to delete document binary", ex);
        }
    }
}
