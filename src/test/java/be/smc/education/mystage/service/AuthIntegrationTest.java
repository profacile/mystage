package be.smc.education.mystage.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class AuthIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("POST /api/auth/register/student → 201 + JWT")
    void registerStudent_validRequest_returns201WithToken() throws Exception {
        // TODO: mockMvc.perform(post("/api/auth/register/student")
        //              .contentType(MediaType.APPLICATION_JSON)
        //              .content("""{ "email": "alice@test.be", ... }"""))
        //       .andExpect(status().isCreated())
        //       .andExpect(jsonPath("$.accessToken").isNotEmpty())
    }

    @Test
    @DisplayName("POST /api/auth/login → 200 + JWT valide")
    void login_validCredentials_returns200WithToken() throws Exception {
        // TODO
    }

    @Test
    @DisplayName("POST /api/auth/login → 401 si mauvais mot de passe")
    void login_wrongPassword_returns401() throws Exception {
        // TODO
    }
}
