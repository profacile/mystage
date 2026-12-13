package be.smc.education.mystage.api.dto.response;

import java.util.List;

public record SchoolStudentResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String fieldOfStudy,
        Integer graduationYear,
        String cvUrl,
        List<SchoolApplicationResponse> applications
) {
}
