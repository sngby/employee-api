package com.example.employeeapi;

public class EmployeeNotFoundException extends RuntimeException {

    private final String employeeNumber;

    public EmployeeNotFoundException(String employeeNumber) {
        super("Employee not found with employee number: " + employeeNumber);
        this.employeeNumber = employeeNumber;
    }

    public String getEmployeeNumber() { return this.employeeNumber; }
}
