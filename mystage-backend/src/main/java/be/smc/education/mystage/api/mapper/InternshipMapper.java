package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.request.CreateInternshipRequest;
import be.smc.education.mystage.api.dto.request.UpdateInternshipRequest;
import be.smc.education.mystage.api.dto.response.InternshipResponse;
import be.smc.education.mystage.domain.entity.Internship;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface InternshipMapper {

    @Mapping(source = "company.id", target = "companyId")
    @Mapping(source = "company.name", target = "companyName")
    @Mapping(source = "company.logoUrl", target = "companyLogoUrl")
    InternshipResponse toResponse(Internship internship);

    // id, createdAt, updatedAt non présents dans le builder (hérités de BaseEntity)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "applications", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    Internship toEntity(CreateInternshipRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "applications", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    void updateEntityFromRequest(UpdateInternshipRequest request, @MappingTarget Internship internship);
}