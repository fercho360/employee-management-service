package com.fernando.employees.repository;

import com.fernando.employees.model.Employee;
import com.fernando.employees.model.Gender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    private Employee employee(String firstName, String paternalLastName, String maternalLastName) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setPaternalLastName(paternalLastName);
        employee.setMaternalLastName(maternalLastName);
        employee.setAge(30);
        employee.setGender(Gender.OTHER);
        employee.setBirthDate(LocalDate.of(1995, 1, 1));
        employee.setPosition("Developer");
        employee.setActive(true);
        return employee;
    }

    @Test
    void searchByName_shouldMatchPartialCaseInsensitive() {
        repository.save(employee("Zulema", "Hernandez", "Paz"));
        repository.save(employee("Fernanda", "Soto", "Hernandez"));

        List<Employee> result = repository.searchByName("hernandez");

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Employee::getFirstName)
                .containsExactlyInAnyOrder("Zulema", "Fernanda");
    }

    @Test
    void searchByName_shouldMatchFirstNamePartially() {
        repository.save(employee("Alejandro", "Cruz", "Mendez"));

        List<Employee> result = repository.searchByName("ALEJ");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFirstName()).isEqualTo("Alejandro");
    }

    @Test
    void searchByName_shouldReturnEmptyWhenNoMatch() {
        repository.save(employee("Alejandro", "Cruz", "Mendez"));

        assertThat(repository.searchByName("zzz")).isEmpty();
    }
}
