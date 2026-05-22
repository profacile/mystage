package be.smc.education.mystage.api.dto.request;

import java.util.List;

public record UpdateStudentRequest(
        String firstName,
        String lastName,
        String school,
        String fieldOfStudy,
        Integer graduationYear,
        String bio,
        String cvUrl,
        List<String> skills
) {
}
