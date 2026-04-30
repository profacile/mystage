package be.smc.education.mystage.service;

import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;
import be.smc.education.mystage.infrastructure.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
@DisplayName("UserService Tests")
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Devrait créer un utilisateur")
    void shouldCreateUser() {
        User user = User.builder()
                .email("test@example.com")
                .password("hashedPassword")
                .role(Role.COMPANY)
                .build();

        User saved = userService.create(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("test@example.com");
        assertThat(saved.getRole()).isEqualTo(Role.COMPANY);
    }

    @Test
    @DisplayName("Devrait empêcher la création avec email dupliqué")
    void shouldPreventDuplicateEmail() {
        User user1 = User.builder()
                .email("test@example.com")
                .password("hash1")
                .role(Role.COMPANY)
                .build();
        userService.create(user1);

        User user2 = User.builder()
                .email("test@example.com")
                .password("hash2")
                .role(Role.STUDENT)
                .build();

        assertThatThrownBy(() -> userService.create(user2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email déjà utilisé");
    }

    @Test
    @DisplayName("Devrait trouver un utilisateur par email")
    void shouldFindByEmail() {
        User user = buildUser("test@example.com");
        userRepository.save(user);

        Optional<User> found = userService.findByEmail("test@example.com");

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Devrait trouver un utilisateur par ID")
    void shouldFindById() {
        User saved = userRepository.save(buildUser("test@example.com"));

        Optional<User> found = userService.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(saved.getId());
    }

    @Test
    @DisplayName("Devrait vérifier l'existence d'un email")
    void shouldCheckEmailExists() {
        userRepository.save(buildUser("test@example.com"));

        assertThat(userService.existsByEmail("test@example.com")).isTrue();
        assertThat(userService.existsByEmail("autre@example.com")).isFalse();
    }

    @Test
    @DisplayName("Devrait récupérer tous les utilisateurs")
    void shouldFindAll() {
        userRepository.save(buildUser("user1@example.com"));
        userRepository.save(buildUser("user2@example.com"));
        userRepository.save(buildUser("user3@example.com"));

        List<User> all = userService.findAll();

        assertThat(all).hasSize(3);
    }

    @Test
    @DisplayName("Devrait mettre à jour un utilisateur")
    void shouldUpdateUser() {
        User saved = userRepository.save(buildUser("test@example.com"));

        User updates = User.builder()
                .email("test@example.com")
                .password("newHashedPassword")
                .role(Role.STUDENT)
                .build();

        User updated = userService.update(saved.getId(), updates);

        assertThat(updated.getRole()).isEqualTo(Role.STUDENT);
        assertThat(updated.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Devrait supprimer un utilisateur")
    void shouldDeleteUser() {
        User saved = userRepository.save(buildUser("test@example.com"));
        Long userId = saved.getId();

        userService.delete(userId);

        assertThat(userRepository.findById(userId)).isEmpty();
    }

    @Test
    @DisplayName("Devrait lancer exception si suppression utilisateur inexistant")
    void shouldThrowExceptionWhenDeletingNonExistentUser() {
        assertThatThrownBy(() -> userService.delete(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private User buildUser(String email) {
        return User.builder()
                .email(email)
                .password("hashedPassword")
                .role(Role.COMPANY)
                .build();
    }
}