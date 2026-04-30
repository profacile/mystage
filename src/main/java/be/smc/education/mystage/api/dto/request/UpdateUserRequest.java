package be.smc.education.mystage.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Email
        String email,

        @Size(min = 8)
        String password,

        Boolean enabled
) {
}