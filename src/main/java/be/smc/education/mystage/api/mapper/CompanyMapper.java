package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.response.CompanyResponse;
import be.smc.education.mystage.domain.entity.Company;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyMapper {

    @Mapping(source = "user.email", target = "email")
    CompanyResponse toResponse(Company company);

    // TODO: UpdateCompanyRequest → Company
    // void updateEntityFromRequest(UpdateCompanyRequest request, @MappingTarget Company company);
}
