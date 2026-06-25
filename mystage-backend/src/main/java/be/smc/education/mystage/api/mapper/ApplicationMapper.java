package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.response.ApplicationResponse;
import be.smc.education.mystage.domain.entity.Application;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ApplicationMapper {

    @Mapping(source = "student.id", target = "studentId")
    @Mapping(source = "student.firstName", target = "studentFirstName")
    @Mapping(source = "student.lastName", target = "studentLastName")
    @Mapping(source = "student.cvUrl", target = "studentCvUrl")
    @Mapping(source = "internship.id", target = "internshipId")
    @Mapping(source = "internship.title", target = "internshipTitle")
    @Mapping(source = "internship.company.name", target = "companyName")
    @Mapping(source = "internship.company.user.email", target = "companyEmail")
    ApplicationResponse toResponse(Application application);
}
