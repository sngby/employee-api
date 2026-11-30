package com.example.employeeapi;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Value("${DEMO_USER_PASSWORD}")
    private String demoUserPassword;

    @Value("${DEMO_ADMIN_PASSWORD}")
    private String demoAdminPassword;

    @AfterEach
    void cleanUp() {
        employeeRepository.deleteAll();
    }

    @Test
    void userCanGetEmployeeList() throws Exception {
        String token = login("alex", demoUserPassword);

        mockMvc.perform(get("/employees")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void userCannotAddEmployee() throws Exception {
        String token = login("alex", demoUserPassword);

        String employeeRequest = """
                {
                "name": "Bob",
                "department" : "IT",
                "salary": 6000,
                "email": "bob@example.com"
                }
                """;

        mockMvc.perform(
                post("/employees")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType("application/JSON")
                .content(employeeRequest)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotGetEmployeeDetails() throws Exception {
        Employee employee = createNewEmployee();

        String token = login("alex", demoUserPassword);

        mockMvc.perform(get("/employees/{employeeNumber}/details",
                employee.getEmployeeNumber())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());

    }

    @Test
    void userCannotUpdateEmployee() throws Exception {
        Employee employee = createNewEmployee();
        String token = login("alex", demoUserPassword);

        String employeeRequest = """
                {
                "name": "Bob",
                "department": "IT",
                "salary": 6000,
                "email": "bob@example.com"
                }
                """;

        mockMvc.perform(
                put("/employees/{employeeNumber}",
                        employee.getEmployeeNumber())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/JSON")
                        .content(employeeRequest)
        ).andExpect(status().isForbidden());
    }

    @Test
    void userCannotDeleteEmployee() throws Exception {
        Employee employee = createNewEmployee();
        String token = login("alex", demoUserPassword);

        mockMvc.perform(delete("/employees/{employeeNumber}",
                employee.getEmployeeNumber())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
        ).andExpect(status().isForbidden());
    }

    @Test
    void adminCanGetEmployeeDetails() throws Exception {
        Employee employee = createNewEmployee();

        String token = login("admin", demoAdminPassword);

        mockMvc.perform(get("/employees/{employeeNumber}/details", employee.getEmployeeNumber())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value(employee.getEmployeeNumber()))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.department").value("Finance"))
                .andExpect(jsonPath("$.salary").value(7000.0))
                .andExpect(jsonPath("$.email").value("alice@example.com"));

    }

    @Test
    void adminCanAddEmployee() throws Exception {
        String token = login("admin", demoAdminPassword);

        String employeeRequest = """
                {
                "name": "Bob",
                "department": "IT",
                "salary": 6000,
                "email": "bob@example.com"
                }
                """;

        mockMvc.perform(
                post("/employees")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/JSON")
                        .content(employeeRequest))
                .andExpect(status().isCreated());
    }

    private Employee createNewEmployee() {
        return employeeRepository.save(
                new Employee(
                        null,
                        "Alice",
                        "Finance",
                        7000,
                        "alice@example.com"
                )
        );
    }

    private String login(String username, String password) throws Exception {
        String loginRequest = """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted(username, password);

        MvcResult result = mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        return JsonPath.read(response, "$.token");
    }
}
