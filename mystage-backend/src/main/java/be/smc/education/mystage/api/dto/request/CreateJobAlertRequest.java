package be.smc.education.mystage.api.dto.request;

import be.smc.education.mystage.domain.enums.AlertFrequency;
import be.smc.education.mystage.domain.enums.InternshipType;
import be.smc.education.mystage.domain.enums.RemoteType;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateJobAlertRequest(
        @Size(max = 120) String keyword,
        @Size(max = 100) String sector,
        @Size(max = 120) String location,
        RemoteType remote,
        InternshipType internshipType,
        Boolean paidOnly,
        @Positive Integer maxDurationWeeks,
        AlertFrequency frequency
) {
}
