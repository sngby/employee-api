package com.example.employeeapi;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "employees")
public class Employee {

        @Schema(description = "Internal database ID", example = "1001")
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        @Schema(description = "Unique employee number assigned by the system",
        example = "EMP1001"
        )
        @Generated(event = EventType.INSERT)
        @Column(name = "employee_number", insertable = false, updatable = false)
        private String employeeNumber;

        @Schema(
                description = "Employee's full name",
                example = "Alex Tan"
        )
        @NotBlank
        private String name;

        @Schema(
                description = "Employee's department",
                example = "IT"
        )
        @NotBlank
        private String department;

        @Schema(
                description = "Employee's annual salary",
                example = "75000"
        )
        @Positive
        private double salary;

        @Schema(description = "Employee's email address", example = "alex@example.com")
        @NotBlank
        @Email
        private String email;

        public Employee() {}

        public Employee(Integer id, String name, String department, double salary, String email) {
                this.id = id;
                this.name = name;
                this.department = department;
                this.salary = salary;
                this.email = email;
        }

        public Integer getId() { return id; }

        public String getEmployeeNumber() { return employeeNumber; }

        public String getName() {
                return name;
        }

        public String getDepartment() {
                return department;
        }

        public double getSalary() {
                return salary;
        }

        public String getEmail() { return email; }

        public void setName(String name) {
                this.name = name;
        }

        public void setDepartment(String department) {
                this.department = department;
        }

        public void setSalary(double salary) {
                this.salary = salary;
        }

        public void setEmail(String email) {
                this.email = email;
        }
}

