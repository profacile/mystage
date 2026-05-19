package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.request.UpdateUserRequest;
import be.smc.education.mystage.api.dto.response.UserResponse;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    @DisplayName("Devrait mapper User → UserResponse")
    void shouldMapEntityToResponse() {
        User user = User.builder()
                .email("christian@profacile.be")
                .password("$2a$10$hashed")
                .role(Role.COMPANY)
                .build();
        user.setId(1L); // id hérité de BaseEntity, non disponible dans le builder

        UserResponse response = mapper.toResponse(user);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("christian@profacile.be");
        assertThat(response.role()).isEqualTo(Role.COMPANY);
        assertThat(response.enabled()).isTrue();
    }

    @Test
    @DisplayName("Devrait retourner null si entité null")
    void shouldReturnNullWhenEntityIsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    @DisplayName("updateFromRequest ne doit pas modifier id, email, password")
    void shouldNotOverwriteProtectedFields() {
        User target = User.builder()
                .email("christian@profacile.be")
                .password("$2a$10$hashed")
                .role(Role.COMPANY)
                .build();
        target.setId(1L);

        // email et password protégés même s'ils sont fournis dans la request
        UpdateUserRequest request = new UpdateUserRequest("new@email.com", "newPassword", false, Role.ADMIN);

        mapper.updateFromRequest(request, target);

        assertThat(target.getId()).isEqualTo(1L);
        assertThat(target.getEmail()).isEqualTo("christian@profacile.be"); // inchangé
        assertThat(target.getPassword()).isEqualTo("$2a$10$hashed");       // inchangé
    }

    @Test
    @DisplayName("updateFromRequest doit modifier role et enabled")
    void shouldUpdateRoleAndEnabled() {
        User target = User.builder()
                .email("christian@profacile.be")
                .password("$2a$10$hashed")
                .role(Role.COMPANY)
                .build();

        UpdateUserRequest request = new UpdateUserRequest(null, null, false, Role.ADMIN);

        mapper.updateFromRequest(request, target);

        assertThat(target.getRole()).isEqualTo(Role.ADMIN);
        assertThat(target.isEnabled()).isFalse();
    }

    @Test
    @DisplayName("updateFromRequest ne doit pas écraser avec des valeurs null")
    void shouldNotOverwriteWithNullValues() {
        User target = User.builder()
                .email("original@example.com")
                .password("originalHash")
                .role(Role.STUDENT)
                .build();

        UpdateUserRequest request = new UpdateUserRequest(null, null, null, null);

        mapper.updateFromRequest(request, target);

        assertThat(target.getEmail()).isEqualTo("original@example.com");
        assertThat(target.getPassword()).isEqualTo("originalHash");
        assertThat(target.getRole()).isEqualTo(Role.STUDENT);
        assertThat(target.isEnabled()).isTrue(); // @Builder.Default → true, non écrasé
    }
}