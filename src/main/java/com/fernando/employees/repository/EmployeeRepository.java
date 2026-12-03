package com.fernando.employees.repository;

import com.fernando.employees.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Persistence for Employee.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Partial, case-insensitive search by name. Matches against first name,
     * paternal last name, and maternal last name.
     */
    @Query("SELECT e FROM Employee e " +
            "WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "   OR LOWER(e.paternalLastName) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "   OR LOWER(e.maternalLastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Employee> searchByName(@Param("name") String name);
}
