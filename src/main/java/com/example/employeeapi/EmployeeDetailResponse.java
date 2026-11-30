package com.example.employeeapi;

public record EmployeeDetailResponse (
        String employeeNumber,
        String name,
        String department,
        double salary,
        String email
) {}
