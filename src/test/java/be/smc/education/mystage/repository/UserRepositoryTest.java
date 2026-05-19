package be.smc.education.mystage.repository;

import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRepository Tests")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    // ── save ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait sauvegarder un utilisateur")
    void shouldSaveUser() {
        User user = buildUser("john@example.com", Role.STUDENT);

        User saved = userRepository.save(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("john@example.com");
        assertThat(saved.getRole()).isEqualTo(Role.STUDENT);
        assertThat(saved.isEnabled()).isTrue();
    }

    // ── findByEmail ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait trouver un utilisateur par email")
    void shouldFindByEmail() {
        userRepository.save(buildUser("john@example.com", Role.STUDENT));

        Optional<User> found = userRepository.findByEmail("john@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("john@example.com");
    }

    @Test
    @DisplayName("Devrait retourner vide si email inexistant")
    void shouldReturnEmptyWhenEmailNotFound() {
        Optional<User> found = userRepository.findByEmail("inconnu@example.com");

        assertThat(found).isEmpty();
    }

    // ── existsByEmail ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait retourner true si email existe")
    void shouldReturnTrueWhenEmailExists() {
        userRepository.save(buildUser("exists@example.com", Role.COMPANY));

        assertThat(userRepository.existsByEmail("exists@example.com")).isTrue();
    }

    @Test
    @DisplayName("Devrait retourner false si email n'existe pas")
    void shouldReturnFalseWhenEmailDoesNotExist() {
        assertThat(userRepository.existsByEmail("ghost@example.com")).isFalse();
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait trouver un utilisateur par ID")
    void shouldFindById() {
        User saved = userRepository.save(buildUser("john@example.com", Role.STUDENT));

        Optional<User> found = userRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(saved.getId());
        assertThat(found.get().getEmail()).isEqualTo("john@example.com");
    }

    @Test
    @DisplayName("Devrait retourner vide si ID inexistant")
    void shouldReturnEmptyWhenIdNotFound() {
        Optional<User> found = userRepository.findById(999L);

        assertThat(found).isEmpty();
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private User buildUser(String email, Role role) {
        return User.builder()
                .email(email)
                .password("hashedPassword")
                .role(role)
                .build();
    }
}