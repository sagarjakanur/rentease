package com.rentease.auth.dto;

/**
 * Authentication response containing a Bearer JWT and user summary.
 */
public record AuthResponse(
        String accessToken,
        String tokenType,
        UserSummaryResponse user
) {
    public static AuthResponse bearer(String accessToken, UserSummaryResponse user) {
        return new AuthResponse(accessToken, "Bearer", user);
    }
}
