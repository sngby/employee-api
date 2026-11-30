package com.example.employeeapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<EmployeeResponse> findAllEmployees() {

        return employeeRepository.findAll()
                .stream()
                .map(employee ->
                        new EmployeeResponse(
                                employee.getEmployeeNumber(),
                                employee.getName(),
                                employee.getDepartment(),
                                employee.getEmail()
                        )
                )
                .toList();
    }

    public EmployeeResponse findEmployeeByEmployeeNumber(String employeeNumber) {

        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> {
                    logger.warn("Employee {} not found", employeeNumber);
                    return new EmployeeNotFoundException(employeeNumber);
                });

        return new EmployeeResponse(
                employee.getEmployeeNumber(),
                employee.getName(),
                employee.getDepartment(),
                employee.getEmail()
        );
    }

    public EmployeeResponse createEmployee(Employee employee) {

        if (employeeRepository.existsByEmailIgnoreCase(employee.getEmail())) {
            throw new DuplicateEmployeeEmailException(employee.getEmail());
        }

        Employee savedEmployee = employeeRepository.save(employee);

        logger.info("Employee {} created successfully", savedEmployee.getEmployeeNumber());

        return new EmployeeResponse(
                savedEmployee.getEmployeeNumber(),
                savedEmployee.getName(),
                savedEmployee.getDepartment(),
                savedEmployee.getEmail()
        );
    }

    public EmployeeResponse updateEmployee(String employeeNumber, UpdateEmployeeRequest request) {
        Employee existingEmployee =
                employeeRepository.findByEmployeeNumber(employeeNumber)
                        .orElseThrow(() -> new EmployeeNotFoundException(employeeNumber));

        existingEmployee.setName(request.name());
        existingEmployee.setDepartment(request.department());
        existingEmployee.setSalary(request.salary());
        existingEmployee.setEmail(request.email());

        Employee updatedEmployee = employeeRepository.save(existingEmployee);

        return new EmployeeResponse(
                updatedEmployee.getEmployeeNumber(),
                updatedEmployee.getName(),
                updatedEmployee.getDepartment(),
                updatedEmployee.getEmail()
        );
    }

    public void deleteEmployee(String employeeNumber) {
        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeNumber));

        employeeRepository.delete(employee);
    }

    public List<EmployeeResponse> searchEmployeesByName(String name){

        return employeeRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(employee -> new EmployeeResponse(
                        employee.getEmployeeNumber(),
                        employee.getName(),
                        employee.getDepartment(),
                        employee.getEmail()
                    ))
                .toList();
    }

    public EmployeeDetailResponse findEmployeeDetailByEmployeeNumber(String employeeNumber) {

        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(employeeNumber));

        return new EmployeeDetailResponse(
                employee.getEmployeeNumber(),
                employee.getName(),
                employee.getDepartment(),
                employee.getSalary(),
                employee.getEmail()
        );
    }
}
