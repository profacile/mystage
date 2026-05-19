package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.request.UpdateCompanyRequest;
import be.smc.education.mystage.api.dto.response.CompanyResponse;
import be.smc.education.mystage.domain.entity.Company;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CompanyMapper {

    @Mapping(source = "user.email", target = "email")
    CompanyResponse toResponse(Company company);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "internships", ignore = true)
    void updateEntityFromRequest(UpdateCompanyRequest request, @MappingTarget Company company);
}