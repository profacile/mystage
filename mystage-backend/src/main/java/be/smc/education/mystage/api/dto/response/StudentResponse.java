package be.smc.education.mystage.api.dto.response;

public record StudentResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String school,
        String fieldOfStudy,
        Integer graduationYear,
        String bio,
        String cvUrl,
        java.util.List<String> skills,
        Long linkedSchoolId,
        String linkedSchoolName
) {
}
