package be.smc.education.mystage.service;

import be.smc.education.mystage.api.dto.response.SchoolApplicationDetailResponse;
import be.smc.education.mystage.api.dto.response.SchoolStudentResponse;
import be.smc.education.mystage.api.mapper.StudentMapper;
import be.smc.education.mystage.application.service.impl.SchoolServiceImpl;
import be.smc.education.mystage.application.service.impl.StudentServiceImpl;
import be.smc.education.mystage.domain.entity.*;
import be.smc.education.mystage.domain.enums.ApplicationStatus;
import be.smc.education.mystage.domain.enums.InternshipTaskStatus;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.ApplicationRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipTaskRepository;
import be.smc.education.mystage.infrastructure.persistence.SchoolRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SchoolServiceTest {

    @Mock SchoolRepository schoolRepository;
    @Mock StudentRepository studentRepository;
    @Mock ApplicationRepository applicationRepository;
    @Mock InternshipTaskRepository taskRepository;
    @InjectMocks SchoolServiceImpl schoolService;

    private static final long SCHOOL_USER_ID = 10L;

    @Test
    @DisplayName("generateUniqueJoinCode : 8 caractères sans caractères ambigus")
    void generateUniqueJoinCode_format() {
        when(schoolRepository.existsByJoinCode(any())).thenReturn(false);

        String code = schoolService.generateUniqueJoinCode();

        assertThat(code).hasSize(8).matches("[ABCDEFGHJKMNPQRSTUVWXYZ23456789]{8}");
    }

    @Test
    @DisplayName("generateUniqueJoinCode : réessaie si le code existe déjà")
    void generateUniqueJoinCode_retriesOnCollision() {
        when(schoolRepository.existsByJoinCode(any())).thenReturn(true, true, false);

        schoolService.generateUniqueJoinCode();

        verify(schoolRepository, times(3)).existsByJoinCode(any());
    }

    @Test
    @DisplayName("getMyStudents : agrège candidatures, convention et livrables")
    void getMyStudents_aggregatesFollowUp() {
        School school = school(1L);
        Student student = student(5L, school);
        Application app = application(100L, student, ApplicationStatus.MATCH_CONFIRMED);
        app.setConventionUrl("/api/v1/files/convention.pdf");

        when(schoolRepository.findByUserId(SCHOOL_USER_ID)).thenReturn(Optional.of(school));
        when(studentRepository.findByLinkedSchoolIdOrderByLastNameAscFirstNameAsc(1L)).thenReturn(List.of(student));
        when(applicationRepository.findByStudentIdInOrderByAppliedAtDesc(List.of(5L))).thenReturn(List.of(app));
        when(taskRepository.findByApplicationIdIn(List.of(100L))).thenReturn(List.of(
                task(app, InternshipTaskStatus.APPROVED),
                task(app, InternshipTaskStatus.SUBMITTED),
                task(app, InternshipTaskStatus.PLANNED)));

        List<SchoolStudentResponse> result = schoolService.getMyStudents(SCHOOL_USER_ID);

        assertThat(result).hasSize(1);
        var summary = result.getFirst().applications().getFirst();
        assertThat(summary.conventionSent()).isTrue();
        assertThat(summary.conventionCompleted()).isFalse();
        assertThat(summary.tasksTotal()).isEqualTo(3);
        assertThat(summary.tasksApproved()).isEqualTo(1);
        assertThat(summary.tasksToReview()).isEqualTo(1);
    }

    @Test
    @DisplayName("getStudentApplication : refuse une candidature d'un étudiant non rattaché")
    void getStudentApplication_otherSchool_notFound() {
        School mine = school(1L);
        Student foreign = student(6L, school(2L));
        Application app = application(200L, foreign, ApplicationStatus.MATCH_CONFIRMED);

        when(schoolRepository.findByUserId(SCHOOL_USER_ID)).thenReturn(Optional.of(mine));
        when(applicationRepository.findById(200L)).thenReturn(Optional.of(app));

        assertThatThrownBy(() -> schoolService.getStudentApplication(SCHOOL_USER_ID, 200L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getStudentApplication : renvoie convention et tâches pour un étudiant rattaché")
    void getStudentApplication_ownStudent_returnsDetail() {
        School mine = school(1L);
        Student student = student(5L, mine);
        Application app = application(100L, student, ApplicationStatus.MATCH_CONFIRMED);
        app.setCompanyCompletedConventionUrl("/api/v1/files/signed.pdf");

        when(schoolRepository.findByUserId(SCHOOL_USER_ID)).thenReturn(Optional.of(mine));
        when(applicationRepository.findById(100L)).thenReturn(Optional.of(app));
        when(taskRepository.findByApplicationIdOrderByPositionAscCreatedAtAsc(100L))
                .thenReturn(List.of(task(app, InternshipTaskStatus.APPROVED)));

        SchoolApplicationDetailResponse detail = schoolService.getStudentApplication(SCHOOL_USER_ID, 100L);

        assertThat(detail.companyCompletedConventionUrl()).isEqualTo("/api/v1/files/signed.pdf");
        assertThat(detail.tasks()).hasSize(1);
        assertThat(detail.application().conventionCompleted()).isTrue();
    }

    @Test
    @DisplayName("removeStudent : détache l'étudiant de l'école")
    void removeStudent_detaches() {
        School mine = school(1L);
        Student student = student(5L, mine);
        when(schoolRepository.findByUserId(SCHOOL_USER_ID)).thenReturn(Optional.of(mine));
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));

        schoolService.removeStudent(SCHOOL_USER_ID, 5L);

        assertThat(student.getLinkedSchool()).isNull();
        verify(studentRepository).save(student);
    }

    @Nested
    @ExtendWith(MockitoExtension.class)
    class StudentJoin {
        @Mock StudentRepository students;
        @Mock StudentMapper mapper;
        @Mock SchoolRepository schools;
        @InjectMocks StudentServiceImpl studentService;

        @Test
        @DisplayName("joinSchool : code valide → rattachement et nom d'école par défaut")
        void joinSchool_validCode() {
            Student student = student(5L, null);
            School school = school(1L);
            when(students.findByUserId(50L)).thenReturn(Optional.of(student));
            when(schools.findByJoinCodeIgnoreCase("ABCD2345")).thenReturn(Optional.of(school));
            when(students.save(student)).thenReturn(student);

            studentService.joinSchool(50L, " ABCD2345 ");

            assertThat(student.getLinkedSchool()).isSameAs(school);
            assertThat(student.getSchool()).isEqualTo("HE Test");
        }

        @Test
        @DisplayName("joinSchool : code inconnu → erreur, aucun rattachement")
        void joinSchool_invalidCode() {
            Student student = student(5L, null);
            when(students.findByUserId(50L)).thenReturn(Optional.of(student));
            when(schools.findByJoinCodeIgnoreCase("NOPE")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> studentService.joinSchool(50L, "NOPE"))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThat(student.getLinkedSchool()).isNull();
            verify(students, never()).save(any());
        }
    }

    // ── Fixtures ─────────────────────────────

    private static School school(Long id) {
        User user = User.builder().email("school" + id + "@test.be").password("x").role(Role.SCHOOL).build();
        user.setId(SCHOOL_USER_ID + id);
        School school = School.builder().user(user).name("HE Test").joinCode("CODE" + id).build();
        school.setId(id);
        return school;
    }

    private static Student student(Long id, School school) {
        User user = User.builder().email("student" + id + "@test.be").password("x").role(Role.STUDENT).build();
        user.setId(100 + id);
        Student student = Student.builder().user(user).firstName("Alice").lastName("Test").linkedSchool(school).build();
        student.setId(id);
        return student;
    }

    private static Application application(Long id, Student student, ApplicationStatus status) {
        User companyUser = User.builder().email("rh@company.be").password("x").role(Role.COMPANY).build();
        Company company = Company.builder().user(companyUser).name("ACME").build();
        Internship internship = Internship.builder().title("Stage Dev").description("d").company(company).build();
        internship.setId(1000 + id);
        Application app = Application.builder().student(student).internship(internship).status(status).build();
        app.setId(id);
        return app;
    }

    private static InternshipTask task(Application app, InternshipTaskStatus status) {
        return InternshipTask.builder().application(app).title("Tâche").status(status).build();
    }
}
