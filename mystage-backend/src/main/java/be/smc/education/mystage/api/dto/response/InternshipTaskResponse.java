package be.smc.education.mystage.api.dto.response;

import be.smc.education.mystage.domain.enums.InternshipTaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record InternshipTaskResponse(
        Long id,
        Long applicationId,
        String title,
        String description,
        String expectedDeliverable,
        LocalDate dueDate,
        Integer position,
        String deliverableUrl,
        String studentComment,
        String reviewComment,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt,
        InternshipTaskStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
