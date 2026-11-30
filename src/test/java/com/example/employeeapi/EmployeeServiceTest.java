package com.example.employeeapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void findEmployeeByEmployeeNumber() {

        Employee employee = mock(Employee.class);

        when(employeeRepository.findByEmployeeNumber("EMP1001"))
                .thenReturn(Optional.of(employee));

        when(employee.getEmployeeNumber()).thenReturn("EMP1001");
        when(employee.getName()).thenReturn("Alex Tan");
        when(employee.getDepartment()).thenReturn("IT");
        when(employee.getEmail()).thenReturn("alex@example.com");

        EmployeeResponse result = employeeService.findEmployeeByEmployeeNumber("EMP1001");

        assertEquals("EMP1001", result.employeeNumber());
        assertEquals("Alex Tan", result.name());
        assertEquals("IT", result.department());
        assertEquals("alex@example.com", result.email());

        verify(employeeRepository, times(1)).findByEmployeeNumber("EMP1001");
    }

    @Test
    void findEmployeeByEmployeeNumber_whenEmployeeDoesNotExist() {
        when(employeeRepository.findByEmployeeNumber("EMP9999"))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.findEmployeeByEmployeeNumber("EMP9999")
        );

        verify(employeeRepository).findByEmployeeNumber("EMP9999");
    }

    @Test
    void createEmployee() {
        Employee employee = new Employee(
                null,
                "John",
                "HR",
                6000,
                "john@example.com"
        );

        Employee savedEmployee = mock(Employee.class);

        when(employeeRepository.existsByEmailIgnoreCase("john@example.com"))
                .thenReturn(false);
        when(employeeRepository.save(employee))
                .thenReturn(savedEmployee);

        when(savedEmployee.getEmployeeNumber()).thenReturn("EMP1003");
        when(savedEmployee.getName()).thenReturn("John");
        when(savedEmployee.getDepartment()).thenReturn("HR");
        when(savedEmployee.getEmail()).thenReturn("john@example.com");

        EmployeeResponse result = employeeService.createEmployee(employee);

        assertEquals("EMP1003", result.employeeNumber());
        assertEquals("John", result.name());
        assertEquals("HR", result.department());
        assertEquals("john@example.com", result.email());

        verify(employeeRepository).save(employee);
        verify(employeeRepository).existsByEmailIgnoreCase("john@example.com");
    }

    @Test
    void createEmployee_whenEmailAlreadyExists() {
        Employee employee = new Employee(
                null,
                "John",
                "HR",
                6000,
                "JOHN@example.com"
        );

        when(employeeRepository.existsByEmailIgnoreCase("JOHN@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateEmployeeEmailException.class,
                () -> employeeService.createEmployee(employee)
        );

        verify(employeeRepository).existsByEmailIgnoreCase("JOHN@example.com");
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void updateEmployee_whenEmployeeExists() {
        Employee existingEmployee = mock(Employee.class);

        when(employeeRepository.findByEmployeeNumber("EMP1001"))
                .thenReturn(Optional.of(existingEmployee));

        when(existingEmployee.getEmployeeNumber()).thenReturn("EMP1001");
        when(existingEmployee.getName()).thenReturn("Alex Tan");
        when(existingEmployee.getDepartment()).thenReturn("Engineering");
        when(existingEmployee.getEmail()).thenReturn("alex.new@example.com");

        UpdateEmployeeRequest request = new UpdateEmployeeRequest(
                "Alex Tan",
                "Engineering",
                5500,
                "alex.new@example.com"
        );

        when(employeeRepository.save(existingEmployee))
                .thenReturn(existingEmployee);

        EmployeeResponse result = employeeService.updateEmployee("EMP1001", request);

        assertEquals("EMP1001", result.employeeNumber());
        assertEquals("Engineering", result.department());
        assertEquals("alex.new@example.com", result.email());

        verify(employeeRepository).save(existingEmployee);
    }

    @Test
    void updateEmployee_whenEmployeeDoesNotExist() {
        UpdateEmployeeRequest request = new UpdateEmployeeRequest(
                "Alex Tan",
                "Engineering",
                5500,
                "alex.new@example.com"
        );

        when(employeeRepository.findByEmployeeNumber("EMP9999"))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.updateEmployee("EMP9999", request)
        );

        verify(employeeRepository).findByEmployeeNumber("EMP9999");
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void deleteEmployee_whenEmployeeExists() {
        Employee employee = mock(Employee.class);

        when(employeeRepository.findByEmployeeNumber("EMP1001"))
                .thenReturn(Optional.of(employee));

        employeeService.deleteEmployee("EMP1001");

        verify(employeeRepository).findByEmployeeNumber("EMP1001");
        verify(employeeRepository).delete(employee);
    }

    @Test
    void deleteEmployee_whenEmployeeDoesNotExist() {
        when(employeeRepository.findByEmployeeNumber("EMP9999"))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                ()->employeeService.deleteEmployee("EMP9999")
        );

        verify(employeeRepository).findByEmployeeNumber("EMP9999");
        verify(employeeRepository, never()).delete(any(Employee.class));

    }

    @Test
    void findAllEmployees_whenEmployeesExist() {

        Employee employee1 = mock(Employee.class);

        when(employee1.getEmployeeNumber()).thenReturn("EMP1001");
        when(employee1.getName()).thenReturn("Alex Tan");
        when(employee1.getDepartment()).thenReturn("IT");
        when(employee1.getEmail()).thenReturn("alex@example.com");

        Employee employee2 = mock(Employee.class);

        when(employee2.getEmployeeNumber()).thenReturn("EMP1002");
        when(employee2.getName()).thenReturn("John");
        when(employee2.getDepartment()).thenReturn("HR");
        when(employee2.getEmail()).thenReturn("john@example.com");

        when(employeeRepository.findAll())
                .thenReturn(List.of(
                        employee1, employee2
                ));

        List<EmployeeResponse> result = employeeService.findAllEmployees();

        assertEquals(2, result.size());
        assertEquals("EMP1001", result.get(0).employeeNumber());
        assertEquals("Alex Tan", result.get(0).name());
        assertEquals("IT", result.get(0).department());
        assertEquals("alex@example.com", result.get(0).email());

        assertEquals("EMP1002", result.get(1).employeeNumber());
        assertEquals("John", result.get(1).name());
        assertEquals("HR", result.get(1).department());
        assertEquals("john@example.com", result.get(1).email());

        verify(employeeRepository).findAll();
    }

    @Test
    void findAllEmployees_whenNoEmployeesExist() {
        when(employeeRepository.findAll())
                .thenReturn(List.of());

        List<EmployeeResponse> result = employeeService.findAllEmployees();

        assertEquals(0, result.size());

        verify(employeeRepository).findAll();

    }

    @Test
    void findEmployeeDetailByEmployeeNumber_whenEmployeeNumberExist() {
        Employee employee = mock(Employee.class);

        when(employeeRepository.findByEmployeeNumber("EMP1001"))
                .thenReturn(Optional.of(employee));

        when(employee.getEmployeeNumber()).thenReturn("EMP1001");
        when(employee.getName()).thenReturn("Alex Tan");
        when(employee.getDepartment()).thenReturn("IT");
        when(employee.getSalary()).thenReturn(5500.0);
        when(employee.getEmail()).thenReturn("alex@example.com");

        EmployeeDetailResponse result = employeeService.findEmployeeDetailByEmployeeNumber("EMP1001");

        assertEquals("EMP1001", result.employeeNumber());
        assertEquals("Alex Tan", result.name());
        assertEquals("IT", result.department());
        assertEquals(5500.0, result.salary());
        assertEquals("alex@example.com", result.email());

        verify(employeeRepository).findByEmployeeNumber("EMP1001");
    }

    @Test
    public void findEmployeeDetailByEmployeeNumber_whenEmployeeNumberDoesNotExist() {

        when(employeeRepository.findByEmployeeNumber("EMP9999"))
                .thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () ->
                employeeService.findEmployeeDetailByEmployeeNumber("EMP9999"));

        verify(employeeRepository).findByEmployeeNumber("EMP9999");
    }

}