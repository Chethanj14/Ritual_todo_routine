package com.ritualtodo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ritualtodo.repository.TaskRepository;
import com.ritualtodo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;
    @Autowired TaskRepository taskRepository;

    @BeforeEach
    void cleanup() {
        taskRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void signup_shouldReturn201_andSeed18DefaultTasks() throws Exception {
        var body = Map.of(
            "name", "Test User",
            "email", "test@example.com",
            "password", "password123",
            "category", "STUDENT"
        );

        var result = mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("test@example.com"))
                .andReturn();

        // Verify 18 default tasks were seeded
        var user = userRepository.findByEmail("test@example.com").orElseThrow();
        long defaultTaskCount = taskRepository.countByUserIdAndIsDefault(user.getId(), true);
        assertThat(defaultTaskCount).isEqualTo(18);
    }

    @Test
    void login_shouldReturn200_withValidCredentials() throws Exception {
        // First signup
        var signupBody = Map.of(
            "name", "Login User",
            "email", "login@example.com",
            "password", "password123",
            "category", "WORKING"
        );
        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupBody)))
                .andExpect(status().isCreated());

        // Then login
        var loginBody = Map.of("email", "login@example.com", "password", "password123");
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void login_shouldReturn401_withWrongPassword() throws Exception {
        var signupBody = Map.of(
            "name", "Bad Login",
            "email", "bad@example.com",
            "password", "password123",
            "category", "STUDENT"
        );
        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupBody)))
                .andExpect(status().isCreated());

        var loginBody = Map.of("email", "bad@example.com", "password", "wrongpassword");
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginBody)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signup_shouldReturn409_onDuplicateEmail() throws Exception {
        var body = Map.of(
            "name", "Dup User",
            "email", "dup@example.com",
            "password", "password123",
            "category", "STUDENT"
        );

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Email already registered"));
    }

    @Test
    void protectedEndpoint_shouldReturn401_withoutToken() throws Exception {
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
