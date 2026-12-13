package be.smc.education.mystage.api.dto.response;

import java.util.List;

public record SchoolApplicationDetailResponse(
        SchoolApplicationResponse application,
        Long studentId,
        String studentFirstName,
        String studentLastName,
        String studentEmail,
        String companyEmail,
        String conventionUrl,
        String companyCompletedConventionUrl,
        List<InternshipTaskResponse> tasks
) {
}
