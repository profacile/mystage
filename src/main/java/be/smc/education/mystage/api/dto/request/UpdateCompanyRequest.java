package be.smc.education.mystage.api.dto.request;

public record UpdateCompanyRequest(
        String name,
        String sector,
        String size,
        String description,
        String website,
        String logoUrl
) {
}
