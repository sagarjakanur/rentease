package com.rentease.organization.dto;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(
        UUID id,
        String actorName,
        String action,
        String entityType,
        UUID entityId,
        String summary,
        Instant createdAt
) {
}
