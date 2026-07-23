package be.smc.education.mystage.api.dto.request;

import java.time.LocalDate;

public record CreateInternshipTaskRequest(
        String title,
        String description,
        String expectedDeliverable,
        LocalDate dueDate
) {}
