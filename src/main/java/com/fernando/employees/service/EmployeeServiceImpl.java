package com.fernando.employees.service;

import com.fernando.employees.config.AppConstants;
import com.fernando.employees.dto.EmployeeRequest;
import com.fernando.employees.dto.EmployeeResponse;
import com.fernando.employees.dto.EmployeeUpdateRequest;
import com.fernando.employees.exception.EmployeeNotFoundException;
import com.fernando.employees.model.Employee;
import com.fernando.employees.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Default implementation of {@link EmployeeService}.
 */
@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<EmployeeResponse> createEmployees(List<EmployeeRequest> requests) {
        List<Employee> employees = requests.stream()
                .map(this::toEntity)
                .toList();
        return repository.saveAll(employees).stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return repository.findAll().stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        return EmployeeResponse.from(findById(id));
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request) {
        Employee employee = findById(id);
        applyUpdate(employee, request);
        return EmployeeResponse.from(repository.save(employee));
    }

    @Override
    public void deleteEmployee(Long id) {
        repository.delete(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchEmployees(String name) {
        return repository.searchByName(name).stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    private Employee findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(String.format(AppConstants.EMPLOYEE_NOT_FOUND, id)));
    }

    private Employee toEntity(EmployeeRequest request) {
        Employee employee = new Employee();
        employee.setFirstName(request.firstName());
        employee.setMiddleName(request.middleName());
        employee.setPaternalLastName(request.paternalLastName());
        employee.setMaternalLastName(request.maternalLastName());
        employee.setAge(request.age());
        employee.setGender(request.gender());
        employee.setBirthDate(request.birthDate());
        employee.setPosition(request.position());
        employee.setActive(request.active() != null ? request.active() : true);
        return employee;
    }

    /**
     * Partial update: only the non-null fields of the request are applied.
     * createdAt is never modified.
     */
    private void applyUpdate(Employee employee, EmployeeUpdateRequest request) {
        if (request.firstName() != null) {
            employee.setFirstName(request.firstName());
        }
        if (request.middleName() != null) {
            employee.setMiddleName(request.middleName());
        }
        if (request.paternalLastName() != null) {
            employee.setPaternalLastName(request.paternalLastName());
        }
        if (request.maternalLastName() != null) {
            employee.setMaternalLastName(request.maternalLastName());
        }
        if (request.age() != null) {
            employee.setAge(request.age());
        }
        if (request.gender() != null) {
            employee.setGender(request.gender());
        }
        if (request.birthDate() != null) {
            employee.setBirthDate(request.birthDate());
        }
        if (request.position() != null) {
            employee.setPosition(request.position());
        }
        if (request.active() != null) {
            employee.setActive(request.active());
        }
    }
}
