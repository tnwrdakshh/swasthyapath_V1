package com.swasthyapath.common.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordEvent(String eventType, String actorId, String actorRole,
                            String resourceType, String resourceId, String details) {
        try {
            AuditLog entry = new AuditLog();
            entry.setEventType(eventType);
            entry.setActorId(actorId);
            entry.setActorRole(actorRole);
            entry.setResourceType(resourceType);
            entry.setResourceId(resourceId);
            entry.setDetails(details);
            auditLogRepository.save(entry);
        } catch (Exception e) {
            log.error("Failed to persist audit event {}: {}", eventType, e.getMessage());
        }
    }
}
