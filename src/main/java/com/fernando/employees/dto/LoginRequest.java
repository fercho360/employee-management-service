package com.fernando.employees.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Login payload for POST /auth/login.
 */
public record LoginRequest(

        @NotBlank(message = "username is required")
        String username,

        @NotBlank(message = "password is required")
        String password
) {
}
