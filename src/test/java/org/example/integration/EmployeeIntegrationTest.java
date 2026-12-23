package org.example.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmployeeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Test 1: Create and retrieve employee
    @Test
    void createAndGetEmployee_shouldWorkTogether() throws Exception {

        String request = """
                {
                    "name": "John",
                    "department": "IT",
                    "salary": 50000
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/employees")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("John"))
                .andReturn();

        Long employeeId = objectMapper.readTree(
                        result.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(get("/api/employees/" + employeeId)
                        .with(user("user").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employeeId))
                .andExpect(jsonPath("$.name").value("John"));
    }

    // Test 2: Update employee using PUT
    @Test
    void updateEmployee_shouldUpdateAllFields() throws Exception {

        Long employeeId = createEmployee();

        String request = """
                {
                    "name": "John Updated",
                    "department": "Finance",
                    "salary": 70000
                }
                """;

        mockMvc.perform(put("/api/employees/" + employeeId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.department").value("Finance"));
    }

    // Test 3: Partially update employee using PATCH
    @Test
    void patchEmployee_shouldUpdateOnlyProvidedFields() throws Exception {

        Long employeeId = createEmployee();

        String request = """
                {
                    "department": "HR"
                }
                """;

        mockMvc.perform(patch("/api/employees/" + employeeId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.department").value("HR"));
    }

    // Test 4: Delete employee
    @Test
    void deleteEmployee_shouldRemoveEmployee() throws Exception {

        Long employeeId = createEmployee();

        mockMvc.perform(delete("/api/employees/" + employeeId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/employees/" + employeeId)
                        .with(user("user").roles("USER")))
                .andExpect(status().isNotFound());
    }

    // Helper method
    private Long createEmployee() throws Exception {

        String request = """
                {
                    "name": "John",
                    "department": "IT",
                    "salary": 50000
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/employees")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(
                        result.getResponse().getContentAsString())
                .get("id").asLong();
    }
}
