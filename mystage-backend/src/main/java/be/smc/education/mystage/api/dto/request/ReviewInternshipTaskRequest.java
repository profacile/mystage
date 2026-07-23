package be.smc.education.mystage.api.dto.request;

import be.smc.education.mystage.domain.enums.InternshipTaskStatus;

public record ReviewInternshipTaskRequest(
        InternshipTaskStatus status,
        String reviewComment
) {}
