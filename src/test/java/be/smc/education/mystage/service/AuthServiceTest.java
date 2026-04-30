package be.smc.education.mystage.service;

import be.smc.education.mystage.api.dto.request.LoginRequest;
import be.smc.education.mystage.api.dto.request.RegisterStudentRequest;
import be.smc.education.mystage.api.dto.request.RegisterCompanyRequest;
import be.smc.education.mystage.api.dto.response.AuthResponse;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;
import be.smc.education.mystage.infrastructure.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Devrait enregistrer un nouvel étudiant")
    void shouldRegisterNewStudent() {
        RegisterStudentRequest request = new RegisterStudentRequest(
                "student@example.com",
                "password123",
                "John",
                "Doe"
        );

        AuthResponse response = authService.registerStudent(request);

        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.role()).isEqualTo("STUDENT");

        User user = userRepository.findByEmail("student@example.com").orElseThrow();
        assertThat(user.getPassword()).isNotEqualTo("password123");
    }

    @Test
    @DisplayName("Devrait enregistrer une nouvelle entreprise")
    void shouldRegisterNewCompany() {
        RegisterCompanyRequest request = new RegisterCompanyRequest(
                "company@example.com",
                "password123",
                "Acme Corp",
                "IT",
                "50-100",
                "https://acme.com"
        );

        AuthResponse response = authService.registerCompany(request);

        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.role()).isEqualTo("COMPANY");
    }

    @Test
    @DisplayName("Devrait rejeter un email déjà existant")
    void shouldRejectDuplicateEmail() {
        RegisterStudentRequest request1 = new RegisterStudentRequest(
                "test@example.com", "password123", "John", "Doe"
        );
        authService.registerStudent(request1);

        RegisterStudentRequest request2 = new RegisterStudentRequest(
                "test@example.com", "password456", "Jane", "Smith"
        );

        assertThatThrownBy(() -> authService.registerStudent(request2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email déjà utilisé");
    }

    @Test
    @DisplayName("Devrait connecter un utilisateur existant")
    void shouldLoginExistingUser() {
        RegisterStudentRequest registerRequest = new RegisterStudentRequest(
                "test@example.com", "password123", "John", "Doe"
        );
        authService.registerStudent(registerRequest);

        LoginRequest loginRequest = new LoginRequest(
                "test@example.com",
                "password123"
        );

        AuthResponse response = authService.login(loginRequest);

        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.tokenType()).isEqualTo("Bearer");
    }

    @Test
    @DisplayName("Devrait rejeter un email inexistant")
    void shouldRejectNonExistentEmail() {
        LoginRequest loginRequest = new LoginRequest(
                "notfound@example.com",
                "password123"
        );

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(Exception.class);
    }
}