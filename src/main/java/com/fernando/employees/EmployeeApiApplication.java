package com.fernando.employees;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Employee API - technical test for a Senior Backend Java role.
 *
 * Resilient, secure and scalable backend service managing an "Employee" entity.
 * Java 17, Spring Boot 3.5.x, Spring Data JPA, Spring Security 6 (JWT), OpenAPI.
 */
@SpringBootApplication
public class EmployeeApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeApiApplication.class, args);
    }
}
