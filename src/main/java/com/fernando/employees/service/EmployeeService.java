package com.fernando.employees.service;

import com.fernando.employees.dto.EmployeeRequest;
import com.fernando.employees.dto.EmployeeResponse;
import com.fernando.employees.dto.EmployeeUpdateRequest;

import java.util.List;

/**
 * Business operations for employees.
 */
public interface EmployeeService {

    List<EmployeeResponse> createEmployees(List<EmployeeRequest> requests);

    List<EmployeeResponse> getAllEmployees();

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request);

    void deleteEmployee(Long id);

    List<EmployeeResponse> searchEmployees(String name);
}
