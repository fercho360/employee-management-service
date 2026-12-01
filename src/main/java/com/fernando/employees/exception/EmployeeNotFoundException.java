package com.fernando.employees.exception;

/**
 * Thrown when an employee cannot be found by id. Mapped to HTTP 404
 * by {@link GlobalExceptionHandler}.
 */
public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
