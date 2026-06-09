package be.smc.education.mystage.api.dto.response;

import be.smc.education.mystage.domain.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        Long studentId,
        String studentFirstName,
        String studentLastName,
        String studentCvUrl,
        Long internshipId,
        String internshipTitle,
        String coverLetter,
        String cvUrl,
        ApplicationStatus status,
        LocalDateTime appliedAt
) {}