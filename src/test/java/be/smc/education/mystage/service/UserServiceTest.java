package be.smc.education.mystage.service;

import be.smc.education.mystage.api.dto.request.UpdateUserRequest;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.api.dto.response.UserResponse;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;
import be.smc.education.mystage.application.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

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

    // ── findByEmail ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait trouver un utilisateur par email")
    void shouldFindByEmail() {
        userRepository.save(buildUser("test@example.com"));

        UserResponse found = userService.findByEmail("test@example.com");

        assertThat(found.email()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Devrait lancer une exception si email introuvable")
    void shouldThrowWhenEmailNotFound() {
        assertThatThrownBy(() -> userService.findByEmail("inconnu@example.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── findById ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait trouver un utilisateur par ID")
    void shouldFindById() {
        User saved = userRepository.save(buildUser("test@example.com"));

        UserResponse found = userService.findById(saved.getId());

        assertThat(found.id()).isEqualTo(saved.getId());
        assertThat(found.email()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Devrait lancer une exception si ID introuvable")
    void shouldThrowWhenIdNotFound() {
        assertThatThrownBy(() -> userService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── existsByEmail ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait vérifier l'existence d'un email")
    void shouldCheckEmailExists() {
        userRepository.save(buildUser("test@example.com"));

        assertThat(userService.existsByEmail("test@example.com")).isTrue();
        assertThat(userService.existsByEmail("autre@example.com")).isFalse();
    }

    // ── findAll ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait récupérer tous les utilisateurs paginés")
    void shouldFindAllPaginated() {
        userRepository.save(buildUser("user1@example.com"));
        userRepository.save(buildUser("user2@example.com"));
        userRepository.save(buildUser("user3@example.com"));

        PageResponse<UserResponse> result = userService.findAll(0, 20);

        assertThat(result.totalElements()).isEqualTo(3);
        assertThat(result.content()).hasSize(3);
    }

    @Test
    @DisplayName("Devrait respecter la pagination")
    void shouldRespectPagination() {
        userRepository.save(buildUser("user1@example.com"));
        userRepository.save(buildUser("user2@example.com"));
        userRepository.save(buildUser("user3@example.com"));

        PageResponse<UserResponse> firstPage = userService.findAll(0, 2);
        PageResponse<UserResponse> secondPage = userService.findAll(1, 2);

        assertThat(firstPage.content()).hasSize(2);
        assertThat(firstPage.totalElements()).isEqualTo(3);
        assertThat(firstPage.totalPages()).isEqualTo(2);
        assertThat(firstPage.last()).isFalse();

        assertThat(secondPage.content()).hasSize(1);
        assertThat(secondPage.last()).isTrue();
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait mettre à jour le rôle et le statut d'un utilisateur")
    void shouldUpdateUser() {
        User saved = userRepository.save(buildUser("test@example.com"));

        UpdateUserRequest request = new UpdateUserRequest(null, null, false, Role.ADMIN);

        UserResponse updated = userService.update(saved.getId(), request);

        assertThat(updated.enabled()).isFalse();
        assertThat(updated.role()).isEqualTo(Role.ADMIN);
        assertThat(updated.email()).isEqualTo("test@example.com"); // email inchangé
    }

    @Test
    @DisplayName("Devrait lancer une exception si utilisateur inexistant lors de l'update")
    void shouldThrowWhenUpdatingNonExistentUser() {
        UpdateUserRequest request = new UpdateUserRequest(null, null, null, null);

        assertThatThrownBy(() -> userService.update(999L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── delete ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Devrait supprimer un utilisateur")
    void shouldDeleteUser() {
        User saved = userRepository.save(buildUser("test@example.com"));
        Long userId = saved.getId();

        userService.delete(userId);

        assertThat(userRepository.findById(userId)).isEmpty();
    }

    @Test
    @DisplayName("Devrait lancer une exception si suppression d'un utilisateur inexistant")
    void shouldThrowWhenDeletingNonExistentUser() {
        assertThatThrownBy(() -> userService.delete(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private User buildUser(String email) {
        return User.builder()
                .email(email)
                .password("hashedPassword")
                .role(Role.COMPANY)
                .build();
    }
}