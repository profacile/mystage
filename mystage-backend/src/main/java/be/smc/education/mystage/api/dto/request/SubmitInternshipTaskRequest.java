package be.smc.education.mystage.api.dto.request;

public record SubmitInternshipTaskRequest(
        String deliverableUrl,
        String studentComment
) {}
