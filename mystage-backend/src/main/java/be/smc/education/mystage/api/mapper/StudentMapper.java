package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.request.UpdateStudentRequest;
import be.smc.education.mystage.api.dto.response.StudentResponse;
import be.smc.education.mystage.domain.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface StudentMapper {

    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "linkedSchool.id", target = "linkedSchoolId")
    @Mapping(source = "linkedSchool.name", target = "linkedSchoolName")
    StudentResponse toResponse(Student student);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "applications", ignore = true)
    @Mapping(target = "linkedSchool", ignore = true)
    void updateEntityFromRequest(UpdateStudentRequest request, @MappingTarget Student student);
}