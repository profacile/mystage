package be.smc.education.mystage.api.dto.response;

public record CompanyResponse(
        Long id,
        String email,
        String name,
        String sector,
        String size,
        String description,
        String website,
        String logoUrl
) {
}
