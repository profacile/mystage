package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.request.UpdateUserRequest;
import be.smc.education.mystage.api.dto.response.UserResponse;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    @DisplayName("Devrait mapper User → UserResponse")
    void shouldMapEntityToResponse() {
        User user = User.builder()
                .id(1L)
                .email("christian@profacile.be")
                .password("$2a$10$hashed")
                .role(Role.COMPANY)
                .enabled(true)
                .build();

        UserResponse response = mapper.toResponse(user);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("christian@profacile.be");
        assertThat(response.getRole()).isEqualTo(Role.COMPANY);
        assertThat(response.isEnabled()).isTrue();
    }

    @Test
    @DisplayName("Devrait retourner null si entité null")
    void shouldReturnNullWhenEntityIsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    @DisplayName("updateFromRequest ne doit pas modifier id, role, enabled")
    void shouldNotOverwriteProtectedFields() {
        User target = User.builder()
                .id(1L)
                .email("christian@profacile.be")
                .password("$2a$10$hashed")
                .role(Role.COMPANY)
                .enabled(true)
                .build();

        UpdateUserRequest request = new UpdateUserRequest("new@email.com", "newPassword", false);

        mapper.updateFromRequest(request, target);

        assertThat(target.getId()).isEqualTo(1L);
        assertThat(target.getRole()).isEqualTo(Role.COMPANY);
        assertThat(target.isEnabled()).isTrue(); // enabled ne doit pas changer même si request dit false
    }

    @Test
    @DisplayName("updateFromRequest ne doit pas écraser avec null")
    void shouldNotOverwriteWithNullValues() {
        User target = User.builder()
                .email("original@example.com")
                .password("originalHash")
                .role(Role.STUDENT)
                .enabled(true)
                .build();

        UpdateUserRequest request = new UpdateUserRequest(null, null, false);

        mapper.updateFromRequest(request, target);

        assertThat(target.getEmail()).isEqualTo("original@example.com");
        assertThat(target.getPassword()).isEqualTo("originalHash");
        assertThat(target.getRole()).isEqualTo(Role.STUDENT);
        assertThat(target.isEnabled()).isTrue(); // enabled reste true malgré request.enabled = false
    }
}