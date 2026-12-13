package be.smc.education.mystage.api.dto.response;

import be.smc.education.mystage.domain.enums.InternshipStatus;
import be.smc.education.mystage.domain.enums.RemoteType;

import java.time.LocalDate;

public record InternshipResponse(
        Long id,
        String title,
        String description,
        String location,
        RemoteType remote,
        LocalDate startDate,
        Integer durationWeeks,
        String sector,
        java.util.List<String> requiredSkills,
        Long companyId,
        String companyName,
        String companyLogoUrl,
        InternshipStatus status,
        be.smc.education.mystage.domain.enums.InternshipType internshipType,
        Boolean paid,
        Integer monthlyCompensation
) {
}
