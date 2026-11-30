package com.example.employeeapi;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EmployeeRepositoryIntegrationTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @AfterEach
    void cleanUp() {
        employeeRepository.deleteAll();
    }

    @Test
    void saveAndFindEmployees() {
        Employee employee = new Employee(
                null,
                "Alice",
                "Finance",
                7000,
                "alice@example.com"
        );

        Employee savedEmployee = employeeRepository.save(employee);

        assertNotNull(savedEmployee.getId());
        assertNotNull(savedEmployee.getEmployeeNumber());

        Employee foundEmployee = employeeRepository.findByEmployeeNumber(savedEmployee.getEmployeeNumber())
                .orElseThrow();

        assertEquals(savedEmployee.getId(), foundEmployee.getId());
        assertEquals(savedEmployee.getEmployeeNumber(), foundEmployee.getEmployeeNumber());
        assertEquals("Alice", foundEmployee.getName());
        assertEquals("Finance", foundEmployee.getDepartment());
        assertEquals(7000, foundEmployee.getSalary());
        assertEquals("alice@example.com", foundEmployee.getEmail());
    }

    @Test
    void findEmployee_whenEmployeeDoesNotExist() {
        Optional<Employee> result = employeeRepository.findByEmployeeNumber("EMP9999");

        assertEquals(Optional.empty(), result);
    }

    @Test
    void deleteEmployee() {
        Employee employee = new Employee(
                null,
                "Bob",
                "HR",
                6000,
                "bob@example.com"
        );

        Employee savedEmployee = employeeRepository.save(employee);

        assertNotNull(savedEmployee.getId());
        assertNotNull(savedEmployee.getEmployeeNumber());

        employeeRepository.deleteById(savedEmployee.getId());

        Optional<Employee> result = employeeRepository.findById(savedEmployee.getId());

        assertEquals(Optional.empty(), result);
        assertTrue(employeeRepository.findByEmployeeNumber(
                savedEmployee.getEmployeeNumber()
        ).isEmpty());
    }
}
