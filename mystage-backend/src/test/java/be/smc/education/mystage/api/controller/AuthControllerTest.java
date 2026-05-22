package be.smc.education.mystage.api.controller;

import be.smc.education.mystage.api.dto.request.LoginRequest;
import be.smc.education.mystage.api.dto.request.RegisterCompanyRequest;
import be.smc.education.mystage.api.dto.request.RegisterStudentRequest;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@DisplayName("AuthController Tests")
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /auth/register/student - inscription réussie")
    void shouldRegisterStudent() throws Exception {
        RegisterStudentRequest request = new RegisterStudentRequest(
                "test@profacile.be", "password123", "John", "Doe"
        );

        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    @DisplayName("POST /auth/register/company - inscription réussie")
    void shouldRegisterCompany() throws Exception {
        RegisterCompanyRequest request = new RegisterCompanyRequest(
                "company@profacile.be", "password123", "Acme", "IT", "50", "https://acme.com"
        );

        mockMvc.perform(post("/api/v1/auth/register/company")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.role").value("COMPANY"));
    }

    @Test
    @DisplayName("POST /auth/register/student - 400 si email déjà utilisé")
    void shouldReturn400OnDuplicateEmail() throws Exception {
        RegisterStudentRequest request = new RegisterStudentRequest(
                "test@profacile.be", "password123", "John", "Doe"
        );

        mockMvc.perform(post("/api/v1/auth/register/student")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/register/student - 400 si données invalides")
    void shouldReturn400OnInvalidData() throws Exception {
        RegisterStudentRequest request = new RegisterStudentRequest(
                "email-invalide", "123", "J", "D"
        );

        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/login - connexion réussie")
    void shouldLogin() throws Exception {
        RegisterStudentRequest register = new RegisterStudentRequest(
                "test@profacile.be", "password123", "John", "Doe"
        );
        mockMvc.perform(post("/api/v1/auth/register/student")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)));

        LoginRequest login = new LoginRequest("test@profacile.be", "password123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    @DisplayName("POST /auth/login - 400 si email inexistant")
    void shouldReturn401OnUnknownEmail() throws Exception {
        LoginRequest login = new LoginRequest("inconnu@profacile.be", "password123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());
    }
}