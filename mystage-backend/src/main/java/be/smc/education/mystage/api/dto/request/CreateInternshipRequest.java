package be.smc.education.mystage.api.dto.request;

import be.smc.education.mystage.domain.enums.RemoteType;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.List;

public record CreateInternshipRequest(
        @NotBlank
        String title,

        @NotBlank
        String description,

        String location,

        @jakarta.validation.constraints.NotNull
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
