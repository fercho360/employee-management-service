package com.fernando.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fernando.employees.model.Employee;
import com.fernando.employees.model.Gender;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Employee data returned by the API.
 */
public record EmployeeResponse(

        Long id,
        String firstName,
        String middleName,
        String paternalLastName,
        String maternalLastName,
        Integer age,
        Gender gender,

        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate birthDate,

        String position,

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime createdAt,

        boolean active
) {

    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getMiddleName(),
                employee.getPaternalLastName(),
                employee.getMaternalLastName(),
                employee.getAge(),
                employee.getGender(),
                employee.getBirthDate(),
                employee.getPosition(),
                employee.getCreatedAt(),
                employee.isActive()
        );
    }
}
