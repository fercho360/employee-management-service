package com.fernando.employees.service;

import com.fernando.employees.dto.EmployeeRequest;
import com.fernando.employees.dto.EmployeeResponse;
import com.fernando.employees.dto.EmployeeUpdateRequest;
import com.fernando.employees.exception.EmployeeNotFoundException;
import com.fernando.employees.model.Employee;
import com.fernando.employees.model.Gender;
import com.fernando.employees.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeServiceImpl service;

    private Employee existingEmployee() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setFirstName("Carlos");
        employee.setMiddleName("Andres");
        employee.setPaternalLastName("Ramirez");
        employee.setMaternalLastName("Lopez");
        employee.setAge(34);
        employee.setGender(Gender.MALE);
        employee.setBirthDate(LocalDate.of(1991, 5, 14));
        employee.setPosition("Backend Developer");
        employee.setActive(true);
        return employee;
    }

    private EmployeeRequest createRequest() {
        return new EmployeeRequest(
                "Lucia", "Fernanda", "Morales", "Diaz", 27, Gender.FEMALE,
                LocalDate.of(1998, 3, 10), "QA Engineer", null);
    }

    @Test
    void createEmployees_shouldPersistAndReturnResponses() {
        EmployeeRequest request = createRequest();
        Employee saved = existingEmployee();
        saved.setId(10L);
        saved.setFirstName("Lucia");

        when(repository.saveAll(anyList())).thenReturn(List.of(saved));

        List<EmployeeResponse> result = service.createEmployees(List.of(request));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).firstName()).isEqualTo("Lucia");
        assertThat(result.get(0).id()).isEqualTo(10L);
        verify(repository).saveAll(anyList());
    }

    @Test
    void createEmployees_shouldCreateSeveralInOneCall() {
        Employee first = existingEmployee();
        first.setId(10L);
        Employee second = existingEmployee();
        second.setId(11L);
        second.setFirstName("Mariana");

        when(repository.saveAll(anyList())).thenReturn(List.of(first, second));

        List<EmployeeResponse> result = service.createEmployees(List.of(createRequest(), createRequest()));

        assertThat(result).hasSize(2);
        assertThat(result).extracting(EmployeeResponse::firstName).containsExactly("Carlos", "Mariana");
    }

    @Test
    void getEmployeeById_shouldReturnEmployeeWhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingEmployee()));

        EmployeeResponse result = service.getEmployeeById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.position()).isEqualTo("Backend Developer");
    }

    @Test
    void getEmployeeById_shouldThrowNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getEmployeeById(99L))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getAllEmployees_shouldReturnAll() {
        when(repository.findAll()).thenReturn(List.of(existingEmployee()));

        assertThat(service.getAllEmployees()).hasSize(1);
    }

    @Test
    void updateEmployee_shouldApplyOnlyNonNullFields() {
        Employee employee = existingEmployee();
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        when(repository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeUpdateRequest update = new EmployeeUpdateRequest(
                null, null, null, null, null, null, null, "Senior Backend Developer", null);

        EmployeeResponse result = service.updateEmployee(1L, update);

        assertThat(result.position()).isEqualTo("Senior Backend Developer");
        assertThat(result.firstName()).isEqualTo("Carlos"); // untouched
        assertThat(result.age()).isEqualTo(34);             // untouched
        assertThat(result.active()).isTrue();                // untouched
        verify(repository).save(employee);
    }

    @Test
    void updateEmployee_shouldThrowNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        EmployeeUpdateRequest update = new EmployeeUpdateRequest(
                null, null, null, null, null, null, null, "Senior Backend Developer", null);

        assertThatThrownBy(() -> service.updateEmployee(99L, update))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void deleteEmployee_shouldDeleteWhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingEmployee()));

        service.deleteEmployee(1L);

        verify(repository).delete(any(Employee.class));
    }

    @Test
    void deleteEmployee_shouldThrowNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteEmployee(99L))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void searchEmployees_shouldDelegateToRepository() {
        when(repository.searchByName("ram")).thenReturn(List.of(existingEmployee()));

        List<EmployeeResponse> result = service.searchEmployees("ram");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).paternalLastName()).isEqualTo("Ramirez");
        verify(repository).searchByName("ram");
    }
}
