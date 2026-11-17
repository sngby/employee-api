package com.example.employeeapi;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EmployeeServiceIntegrationTest {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @AfterEach
    void cleanUp() {
        employeeRepository.deleteAll();
    }

    @Test
    void createAndFindEmployee() {
        Employee employee = new Employee(
                null,
                "Charlie",
                "IT",
                8000,
                "charlie@example.com"
        );

        EmployeeResponse createdEmployee =
                employeeService.createEmployee(employee);

        assertNotNull(createdEmployee.employeeNumber());

        EmployeeResponse result =
                employeeService.findEmployeeByEmployeeNumber(createdEmployee.employeeNumber());

        assertEquals(createdEmployee.employeeNumber(), result.employeeNumber());
        assertEquals("Charlie", result.name());
        assertEquals("IT", result.department());
        assertEquals("charlie@example.com", result.email());
    }

    @Test
    void createEmployee_whenEmailDiffersOnlyByCase_shouldViolateDatabaseConstraint() {
        Employee firstEmployee = new Employee(
                null,
                "Alice",
                "Finance",
                7000,
                "alice@example.com"
        );

        Employee secondEmployee = new Employee(
                null,
                "Alice Tan",
                "Finance",
                7500,
                "ALICE@example.com"
        );

        employeeRepository.saveAndFlush(firstEmployee);

        assertThrows(DataIntegrityViolationException.class,
                () ->employeeRepository.saveAndFlush(secondEmployee));
    }
}
