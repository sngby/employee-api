package com.example.employeeapi;

public record LoginResponse(
        String token,
        String role
) { }
