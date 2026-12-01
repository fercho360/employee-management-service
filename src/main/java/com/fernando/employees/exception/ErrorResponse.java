package com.fernando.employees.exception;

import java.time.LocalDateTime;

/**
 * Consistent error body returned by the API for every failure.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
