package be.smc.education.mystage.api.dto.request;

import be.smc.education.mystage.domain.enums.RemoteType;

public record InternshipSearchRequest(
        String keyword,
        String company,
        String sector,
        String location,
        RemoteType remote
) {
}
