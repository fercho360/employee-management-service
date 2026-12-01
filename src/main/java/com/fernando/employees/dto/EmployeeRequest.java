package com.fernando.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fernando.employees.model.Gender;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

/**
 * Payload for creating an employee. Used by POST /api/v1/employees
 * (single object or array, both accepted).
 */
public record EmployeeRequest(

        @NotBlank(message = "firstName is required")
        String firstName,

        String middleName,

        @NotBlank(message = "paternalLastName is required")
        String paternalLastName,

        String maternalLastName,

        @NotNull(message = "age is required")
        @Min(value = 18, message = "age must be at least 18")
        @Max(value = 100, message = "age must be at most 100")
        Integer age,

        Gender gender,

        @NotNull(message = "birthDate is required")
        @Past(message = "birthDate must be in the past")
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate birthDate,

        @NotBlank(message = "position is required")
        String position,

        // Optional: when absent, the employee is created as active.
        Boolean active
) {
}
