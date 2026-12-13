package be.smc.education.mystage.api.dto.request;

import be.smc.education.mystage.domain.enums.RemoteType;

import java.time.LocalDate;
import java.util.List;

public record UpdateInternshipRequest(
        String title,
        String description,
        String location,
        RemoteType remote,
        LocalDate startDate,
        Integer durationWeeks,
        String sector,
        List<String> requiredSkills,
        be.smc.education.mystage.domain.enums.InternshipType internshipType,
        Boolean paid,
        @jakarta.validation.constraints.PositiveOrZero Integer monthlyCompensation
) {
}
