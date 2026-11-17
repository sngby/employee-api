package com.example.employeeapi;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    List<Employee> findByNameContainingIgnoreCase(String name);

    Optional<Employee> findByEmployeeNumber(String employeeNumber);

    boolean existsByEmailIgnoreCase(String email);
}
