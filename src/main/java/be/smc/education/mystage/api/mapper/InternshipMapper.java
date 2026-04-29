package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.request.CreateInternshipRequest;
import be.smc.education.mystage.api.dto.response.InternshipResponse;
import be.smc.education.mystage.domain.entity.Internship;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InternshipMapper {

    @Mapping(source = "company.id", target = "companyId")
    @Mapping(source = "company.name", target = "companyName")
    @Mapping(source = "company.logoUrl", target = "companyLogoUrl")
    InternshipResponse toResponse(Internship internship);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "applications", ignore = true)
    Internship toEntity(CreateInternshipRequest request);

    // TODO: UpdateInternshipRequest → Internship (patch partiel)
    // void updateEntityFromRequest(UpdateInternshipRequest request, @MappingTarget Internship internship);
}
