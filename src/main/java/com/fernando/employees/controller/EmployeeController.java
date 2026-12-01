package com.fernando.employees.controller;

import com.fernando.employees.dto.EmployeeRequest;
import com.fernando.employees.dto.EmployeeResponse;
import com.fernando.employees.dto.EmployeeUpdateRequest;
import com.fernando.employees.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Employee REST API (versioned under /api/v1).
 * All endpoints require a valid JWT (see POST /auth/login).
 */
@RestController
@RequestMapping("/api/v1/employees")
@Tag(name = "Employees", description = "Employee management endpoints")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    @Operation(summary = "List all employees")
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/search")
    @Operation(summary = "Search employees by name",
            description = "Partial, case-insensitive match against first name, paternal last name and maternal last name.")
    public ResponseEntity<List<EmployeeResponse>> searchEmployees(@RequestParam String name) {
        return ResponseEntity.ok(employeeService.searchEmployees(name));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one employee by id")
    public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @PostMapping
    @Operation(summary = "Create one or several employees",
            description = "Accepts a single JSON object or a JSON array in the same request.")
    public ResponseEntity<List<EmployeeResponse>> createEmployees(@Valid @RequestBody List<EmployeeRequest> requests) {
        List<EmployeeResponse> created = employeeService.createEmployees(requests);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an employee",
            description = "Partial update: only the non-null fields are applied.")
    public ResponseEntity<EmployeeResponse> updateEmployee(@PathVariable Long id,
                                                           @Valid @RequestBody EmployeeUpdateRequest request) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee by id")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
