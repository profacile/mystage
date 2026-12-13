package be.smc.education.mystage.api.dto.response;

import be.smc.education.mystage.domain.enums.ApplicationAdminStatus;
import be.smc.education.mystage.domain.enums.ApplicationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Vue école d'une candidature : sans lettre de motivation ni notes internes. */
public record SchoolApplicationResponse(
        Long id,
        Long internshipId,
        String internshipTitle,
        String companyName,
        String location,
        LocalDate startDate,
        Integer durationWeeks,
        ApplicationStatus status,
        ApplicationAdminStatus adminStatus,
        boolean conventionSent,
        boolean conventionCompleted,
        int tasksTotal,
        int tasksApproved,
        int tasksToReview,
        LocalDateTime appliedAt
) {
}
