package com.fernando.employees.config;

/**
 * Shared constants (messages and security-related values).
 */
public final class AppConstants {

    private AppConstants() {
    }

    public static final String EMPLOYEE_NOT_FOUND = "Employee not found with id: %s";

    public static final String BEARER_PREFIX = "Bearer ";

    public static final String AUTHORIZATION_HEADER = "Authorization";
}
