package com.example.employeeapi;

public class DuplicateEmployeeEmailException extends RuntimeException {

    public DuplicateEmployeeEmailException(String email) {
        super("An employee with email address " + email + " already exists");
    }
}
