package be.smc.education.mystage.api.dto.request;

import jakarta.validation.constraints.Size;

public record UpdateSchoolRequest(
        @Size(max = 255) String name,
        @Size(max = 120) String city,
        @Size(max = 160) String contactName,
        @Size(max = 40) String phone,
        @Size(max = 500) String website
) {
}
