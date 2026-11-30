package com.example.employeeapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void hello() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello from my Employee API!"));
    }

    @Test
    void getEmployeeByEmployeeNumber() throws Exception {
        EmployeeResponse response =
                new EmployeeResponse(
                        "EMP1001",
                        "Alex Tan",
                        "IT",
                        "alex@example.com"
                );

        when(employeeService.findEmployeeByEmployeeNumber("EMP1001"))
                .thenReturn(response);

        mockMvc.perform(get("/employees/EMP1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value("EMP1001"))
                .andExpect(jsonPath("$.name").value("Alex Tan"))
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.email").value("alex@example.com"));
    }

    @Test
    void searchEmployeesByName() throws Exception {
        EmployeeResponse response = new EmployeeResponse(
                "EMP1001",
                "Alex Tan",
                "IT",
                "alex@example.com"
        );

        when(employeeService.searchEmployeesByName("ale"))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/employees/search?name=ale"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeNumber").value("EMP1001"))
                .andExpect(jsonPath("$[0].name").value("Alex Tan"))
                .andExpect(jsonPath("$[0].department").value("IT"))
                .andExpect(jsonPath("$[0].email").value("alex@example.com"));
    }

    @Test
    void searchEmployeesByName_whenEmployeeDoesNotExist() throws Exception {
        when(employeeService.searchEmployeesByName("nobody"))
                .thenReturn(List.of());

        mockMvc.perform(get("/employees/search?name=nobody"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void searchEmployeesByName_whenRequestParamIsNotSupplied() throws Exception {

       mockMvc.perform(get("/employees/search"))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message").value("Required request parameter is missing"));
    }

    @Test
    void getEmployeeByEmployeeNumber_whenEmployeeDoesNotExist() throws Exception {

        when(employeeService.findEmployeeByEmployeeNumber("EMP9999"))
                .thenThrow(new EmployeeNotFoundException("EMP9999"));

        mockMvc.perform(get("/employees/EMP9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with employee number: EMP9999"));
    }

    @Test
    void createEmployee() throws Exception {

        EmployeeResponse response =
                new EmployeeResponse(
                        "EMP1002",
                        "Alice",
                        "Finance",
                        "alice@example.com"
                );

        when(employeeService.createEmployee(any(Employee.class)))
                .thenReturn(response);

        String requestBody = """
                {
                    "name": "Alice",
                    "department": "Finance",
                    "salary": 7000,
                    "email": "alice@example.com"
                }
                """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
        ).andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeNumber").value("EMP1002"))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.department").value("Finance"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void createEmployee_whenEmailAlreadyExists() throws Exception {

        when(employeeService.createEmployee(any(Employee.class)))
                .thenThrow(new DuplicateEmployeeEmailException("ALICE@example.com"));

        String requestBody = """
                {
                    "name": "Alice",
                    "department": "Finance",
                    "salary": 7000,
                    "email": "ALICE@example.com"
                }
                """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
        )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "An employee with email address ALICE@example.com already exists"
                ));
    }

    @Test
    void createEmployee_whenRequestIsInvalid() throws Exception {

        String requestBody = """
                {
                    "name": "",
                    "department": "IT",
                    "salary": 0,
                    "email": "test@example.com"
                }
                """;

        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
        ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.salary").exists());

    }

    @Test
    void updateEmployee() throws Exception {

        EmployeeResponse response =
                new EmployeeResponse(
                        "EMP1001",
                        "Alex Tan Updated",
                        "Engineering",
                        "alex.updated@example.com"
                );

        when(employeeService.updateEmployee(
                eq("EMP1001"),
                any(UpdateEmployeeRequest.class)
        )).thenReturn(response);

        String requestBody = """
                {
                    "name": "Alex Tan Updated",
                    "department": "Engineering",
                    "salary": 8500,
                    "email": "alex.updated@example.com"
                }
                """;

        mockMvc.perform(put("/employees/EMP1001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value("EMP1001"))
                .andExpect(jsonPath("$.name").value("Alex Tan Updated"))
                .andExpect(jsonPath("$.department").value("Engineering"))
                .andExpect(jsonPath("$.email").value("alex.updated@example.com"));

    }

    @Test
    void updateEmployee_whenEmployeeDoesNotExist() throws Exception {
        when(employeeService.updateEmployee(
                eq("EMP9999"),
                any(UpdateEmployeeRequest.class)
        )).thenThrow(new EmployeeNotFoundException("EMP9999"));

        String requestBody = """
                {
                    "name": "Someone",
                    "department": "IT",
                    "salary": 7000,
                    "email": "someone@example.com"
                }
                """;

        mockMvc.perform(put("/employees/EMP9999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with employee number: EMP9999"));
    }

    @Test
    void deleteEmployee() throws Exception {
       mockMvc.perform(delete("/employees/EMP1001"))
               .andExpect(status().isNoContent());

       verify(employeeService).deleteEmployee("EMP1001");

    }

    @Test
    void deleteEmployee_whenEmployeeDoesNotExist() throws Exception {
        doThrow(new EmployeeNotFoundException("EMP9999"))
                .when(employeeService)
                .deleteEmployee("EMP9999");

        mockMvc.perform(delete("/employees/EMP9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Employee not found with employee number: EMP9999"));
    }

    @Test
    void getEmployeeDetailByEmployeeNumber() throws Exception {
        EmployeeDetailResponse response = new EmployeeDetailResponse(
                "EMP1001",
                "Alex Tan",
                "IT",
                5500.0,
                "alex@example.com"
        );

        when(employeeService.findEmployeeDetailByEmployeeNumber("EMP1001"))
                .thenReturn(response);

        mockMvc.perform(get("/employees/EMP1001/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value("EMP1001"))
                .andExpect(jsonPath("$.name").value("Alex Tan"))
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.salary").value(5500.0))
                .andExpect(jsonPath("$.email").value("alex@example.com"));

    }
}
