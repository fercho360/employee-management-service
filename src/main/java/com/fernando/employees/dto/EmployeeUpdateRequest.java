package com.fernando.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fernando.employees.model.Gender;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Payload for updating an employee. Used by PUT /api/v1/employees/{id}.
 *
 * Every field is optional: only the non-null fields are applied (partial update).
 * String fields use @Size instead of @NotBlank so that a null value means
 * "not provided" while an empty string is still rejected.
 */
public record EmployeeUpdateRequest(

        @Size(min = 1, message = "firstName must not be blank")
        String firstName,

        String middleName,

        @Size(min = 1, message = "paternalLastName must not be blank")
        String paternalLastName,

        String maternalLastName,

        @Min(value = 18, message = "age must be at least 18")
        @Max(value = 100, message = "age must be at most 100")
        Integer age,

        Gender gender,

        @Past(message = "birthDate must be in the past")
        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate birthDate,

        @Size(min = 1, message = "position must not be blank")
        String position,

        Boolean active
) {
}
