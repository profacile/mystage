package be.smc.education.mystage.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinSchoolRequest(
        @NotBlank @Size(max = 12)
        String joinCode
) {
}
