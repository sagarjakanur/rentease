package com.rentease.security;

import java.util.UUID;

/**
 * Request-scoped ThreadLocal holding the authenticated tenant and actor identifiers.
 */
public final class TenantContext {

    private static final ThreadLocal<UUID> ORGANIZATION_ID = new ThreadLocal<>();
    private static final ThreadLocal<UUID> USER_ID = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID organizationId, UUID userId) {
        ORGANIZATION_ID.set(organizationId);
        USER_ID.set(userId);
    }

    public static UUID getOrganizationId() {
        return ORGANIZATION_ID.get();
    }

    public static UUID requireOrganizationId() {
        UUID orgId = ORGANIZATION_ID.get();
        if (orgId == null) {
            throw new IllegalStateException("Organization context is required for this operation");
        }
        return orgId;
    }

    public static UUID getUserId() {
        return USER_ID.get();
    }

    public static UUID requireUserId() {
        UUID userId = USER_ID.get();
        if (userId == null) {
            throw new IllegalStateException("Authenticated user context is required");
        }
        return userId;
    }

    public static void clear() {
        ORGANIZATION_ID.remove();
        USER_ID.remove();
    }
}
