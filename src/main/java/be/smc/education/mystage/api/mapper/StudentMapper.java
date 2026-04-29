// ══════════════════════════════════════════
// MAPSTRUCT MAPPERS
// ══════════════════════════════════════════

// ── StudentMapper ─────────────────────────
package be.smc.education.mystage.api.mapper;

import be.smc.education.mystage.api.dto.response.StudentResponse;
import be.smc.education.mystage.domain.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(source = "user.email", target = "email")
    StudentResponse toResponse(Student student);

    // TODO: UpdateStudentRequest → Student (patch partiel)
    // void updateEntityFromRequest(UpdateStudentRequest request, @MappingTarget Student student);
}


// ── CompanyMapper ─────────────────────────


// ── InternshipMapper ──────────────────────


// ── ApplicationMapper ─────────────────────

