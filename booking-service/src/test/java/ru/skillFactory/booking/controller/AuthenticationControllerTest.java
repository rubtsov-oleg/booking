package ru.skillFactory.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.skillFactory.booking.config.TestConfig;
import ru.skillFactory.booking.dto.auth.LoginRequestDto;
import ru.skillFactory.booking.dto.auth.RegistrationRequestDto;
import ru.skillFactory.booking.dto.user.UserManagementDto;
import ru.skillFactory.booking.model.auth.Role;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.sql.init.mode=never",
        "spring.sql.init.data-locations=",
        "spring.sql.init.schema-locations=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestConfig.class)
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testRegister_ValidData_ShouldReturnOk() throws Exception {
        RegistrationRequestDto request = new RegistrationRequestDto();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPassword("password123");

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists());
    }

    @Test
    void testRegister_DuplicateUsername_ShouldReturnBadRequest() throws Exception {
        RegistrationRequestDto request = new RegistrationRequestDto();
        request.setUsername("existinguser");
        request.setEmail("test2@example.com");
        request.setPassword("password123");

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Username already exists"));
    }

    @Test
    void testLogin_ValidCredentials_ShouldReturnToken() throws Exception {
        RegistrationRequestDto registration = new RegistrationRequestDto();
        registration.setUsername("logintest");
        registration.setEmail("logintest@example.com");
        registration.setPassword("password123");

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registration)))
                .andExpect(status().isOk());

        LoginRequestDto login = new LoginRequestDto();
        login.setUsername("logintest");
        login.setPassword("password123");

        mockMvc.perform(post("/user/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists());
    }

    @Test
    void testLogin_InvalidCredentials_ShouldReturnUnauthorized() throws Exception {
        LoginRequestDto login = new LoginRequestDto();
        login.setUsername("nonexistent");
        login.setPassword("wrongpassword");

        mockMvc.perform(post("/user/auth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCreateUser_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        UserManagementDto user = new UserManagementDto();
        user.setUsername("newuser");
        user.setEmail("newuser@example.com");
        user.setPassword("password123");
        user.setRole(Role.USER);

        mockMvc.perform(post("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUpdateUser_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        UserManagementDto user = new UserManagementDto();
        user.setUsername("updateduser");
        user.setEmail("updated@example.com");
        user.setPassword("password123");
        user.setRole(Role.USER);

        mockMvc.perform(patch("/user")
                        .param("userId", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testDeleteUser_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(delete("/user")
                        .param("userId", UUID.randomUUID().toString()))
                .andExpect(status().isUnauthorized());
    }
}
