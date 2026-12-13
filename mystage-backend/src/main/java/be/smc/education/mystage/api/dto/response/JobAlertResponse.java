package be.smc.education.mystage.api.dto.response;

import be.smc.education.mystage.domain.enums.AlertFrequency;
import be.smc.education.mystage.domain.enums.InternshipType;
import be.smc.education.mystage.domain.enums.RemoteType;

import java.time.LocalDateTime;

public record JobAlertResponse(
        Long id,
        String keyword,
        String sector,
        String location,
        RemoteType remote,
        InternshipType internshipType,
        boolean paidOnly,
        Integer maxDurationWeeks,
        AlertFrequency frequency,
        LocalDateTime lastSentAt,
        LocalDateTime createdAt
) {
}
