package com.fernando.employees.dto;

/**
 * Login response returned by POST /auth/login.
 *
 * @param token     signed JWT
 * @param type      always "Bearer"
 * @param expiresIn token lifetime in seconds
 */
public record AuthResponse(
        String token,
        String type,
        long expiresIn
) {
}
