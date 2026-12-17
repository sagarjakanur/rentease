package com.rentease.common.audit;

import com.rentease.security.TenantContext;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Records audit events in the current database transaction.
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(String action, String entityType, UUID entityId, String summary) {
        UUID actorUserId = TenantContext.requireUserId();
        UUID organizationId = TenantContext.getOrganizationId();
        auditLogRepository.save(new AuditLog(
                organizationId,
                actorUserId,
                action,
                entityType,
                entityId,
                summary
        ));
    }

    public void recordForOrganization(
            UUID organizationId,
            UUID actorUserId,
            String action,
            String entityType,
            UUID entityId,
            String summary
    ) {
        auditLogRepository.save(new AuditLog(
                organizationId,
                actorUserId,
                action,
                entityType,
                entityId,
                summary
        ));
    }
}
