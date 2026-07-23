package be.smc.education.mystage.api.dto.response;

import be.smc.education.mystage.domain.enums.ApplicationStatus;
import be.smc.education.mystage.domain.enums.ApplicationAdminStatus;

import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        Long studentId,
        String studentFirstName,
        String studentLastName,
        String studentCvUrl,
        Long internshipId,
        String internshipTitle,
        String companyName,
        String companyEmail,
        String coverLetter,
        String cvUrl,
        ApplicationStatus status,
        ApplicationAdminStatus adminStatus,
        String adminNotes,
        String conventionUrl,
        String companyCompletedConventionUrl,
        LocalDateTime appliedAt
) {}
