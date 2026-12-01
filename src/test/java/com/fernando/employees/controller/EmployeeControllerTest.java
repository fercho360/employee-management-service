package com.fernando.employees.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fernando.employees.dto.EmployeeResponse;
import com.fernando.employees.exception.EmployeeNotFoundException;
import com.fernando.employees.model.Gender;
import com.fernando.employees.security.JwtService;
import com.fernando.employees.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller slice tests. Security filters are disabled here (see
 * SecurityIntegrationTest for the JWT flow); the focus is routing,
 * status codes and validation.
 */
@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    // The @WebMvcTest slice includes the security filter chain (and therefore
    // the JwtAuthenticationFilter), but @Service beans are excluded from the
    // slice, so JwtService must be mocked for the context to load.
    @MockBean
    private JwtService jwtService;

    private EmployeeResponse sampleResponse() {
        return new EmployeeResponse(
                1L, "Carlos", "Andres", "Ramirez", "Lopez", 34, Gender.MALE,
                LocalDate.of(1991, 5, 14), "Backend Developer",
                LocalDateTime.of(2026, 12, 1, 10, 0, 0), true);
    }

    @Test
    void getAllEmployees_shouldReturn200WithList() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Carlos"))
                .andExpect(jsonPath("$[0].paternalLastName").value("Ramirez"));
    }

    @Test
    void getEmployeeById_shouldReturn200WhenFound() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.position").value("Backend Developer"));
    }

    @Test
    void getEmployeeById_shouldReturn404WhenMissing() throws Exception {
        when(employeeService.getEmployeeById(anyLong()))
                .thenThrow(new EmployeeNotFoundException("Employee not found with id: 99"));

        mockMvc.perform(get("/api/v1/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Employee not found with id: 99"));
    }

    @Test
    void createEmployees_shouldAcceptSingleObjectAndReturn201() throws Exception {
        when(employeeService.createEmployees(any())).thenReturn(List.of(sampleResponse()));

        String singleObject = """
                {
                  "firstName": "Lucia",
                  "middleName": "Fernanda",
                  "paternalLastName": "Morales",
                  "maternalLastName": "Diaz",
                  "age": 27,
                  "gender": "FEMALE",
                  "birthDate": "10-03-1998",
                  "position": "QA Engineer"
                }
                """;

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(singleObject))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].firstName").value("Carlos"));
    }

    @Test
    void createEmployees_shouldAcceptArrayAndReturn201() throws Exception {
        when(employeeService.createEmployees(any())).thenReturn(List.of(sampleResponse()));

        String array = """
                [
                  {"firstName": "Lucia", "paternalLastName": "Morales", "age": 27,
                   "birthDate": "10-03-1998", "position": "QA Engineer"},
                  {"firstName": "Pedro", "paternalLastName": "Soto", "age": 31,
                   "birthDate": "05-07-1994", "position": "DevOps Engineer"}
                ]
                """;

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(array))
                .andExpect(status().isCreated());
    }

    @Test
    void createEmployees_shouldReturn400WhenValidationFails() throws Exception {
        String invalid = """
                {
                  "firstName": "",
                  "paternalLastName": "Morales",
                  "age": 15,
                  "birthDate": "10-03-2030",
                  "position": "QA Engineer"
                }
                """;

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void updateEmployee_shouldReturn200OnPartialUpdate() throws Exception {
        EmployeeResponse updated = new EmployeeResponse(
                1L, "Carlos", "Andres", "Ramirez", "Lopez", 34, Gender.MALE,
                LocalDate.of(1991, 5, 14), "Senior Backend Developer",
                LocalDateTime.of(2026, 12, 1, 10, 0, 0), true);
        when(employeeService.updateEmployee(anyLong(), any())).thenReturn(updated);

        mockMvc.perform(put("/api/v1/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"position\": \"Senior Backend Developer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Senior Backend Developer"));
    }

    @Test
    void updateEmployee_shouldReturn404WhenMissing() throws Exception {
        when(employeeService.updateEmployee(anyLong(), any()))
                .thenThrow(new EmployeeNotFoundException("Employee not found with id: 99"));

        mockMvc.perform(put("/api/v1/employees/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"position\": \"Senior Backend Developer\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteEmployee_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/v1/employees/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteEmployee_shouldReturn404WhenMissing() throws Exception {
        doThrow(new EmployeeNotFoundException("Employee not found with id: 99"))
                .when(employeeService).deleteEmployee(99L);

        mockMvc.perform(delete("/api/v1/employees/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchEmployees_shouldReturn200WithMatches() throws Exception {
        when(employeeService.searchEmployees(anyString())).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/employees/search").param("name", "ram"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paternalLastName").value("Ramirez"));
    }
}
