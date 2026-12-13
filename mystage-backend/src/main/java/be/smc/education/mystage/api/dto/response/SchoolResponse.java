package be.smc.education.mystage.api.dto.response;

public record SchoolResponse(
        Long id,
        String email,
        String name,
        String city,
        String contactName,
        String phone,
        String website,
        String joinCode,
        long studentCount
) {
}
