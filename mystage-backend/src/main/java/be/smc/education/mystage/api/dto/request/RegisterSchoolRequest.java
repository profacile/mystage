package be.smc.education.mystage.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterSchoolRequest(
        @NotBlank @Email
        String email,

        @NotBlank @Size(min = 8)
        String password,

        @NotBlank @Size(max = 255)
        String name,

        @Size(max = 120)
        String city,

        @Size(max = 160)
        String contactName,

        @Size(max = 40)
        String phone,

        @Size(max = 500)
        String website
) {
}
