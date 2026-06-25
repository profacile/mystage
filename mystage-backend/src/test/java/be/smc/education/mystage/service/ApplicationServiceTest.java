package be.smc.education.mystage.service;

import be.smc.education.mystage.api.mapper.ApplicationMapper;
import be.smc.education.mystage.application.service.impl.ApplicationServiceImpl;
import be.smc.education.mystage.domain.entity.Application;
import be.smc.education.mystage.domain.entity.Company;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.ApplicationStatus;
import be.smc.education.mystage.domain.enums.RemoteType;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.email.EmailService;
import be.smc.education.mystage.infrastructure.persistence.ApplicationRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock ApplicationRepository applicationRepository;
    @Mock StudentRepository studentRepository;
    @Mock InternshipRepository internshipRepository;
    @Mock UserRepository userRepository;
    @Mock ApplicationMapper applicationMapper;
    @Mock EmailService emailService;
    @InjectMocks ApplicationServiceImpl applicationService;

    @Test
    void getApplicationsForInternship_fromAnotherCompany_isRejected() {
        Internship internship = buildApplication(10L, 20L).getInternship();
        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

        assertThatThrownBy(() -> applicationService.getApplicationsForInternship(99L, 1L, 0, 20))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(applicationRepository, never()).findByInternshipId(any(), any(Pageable.class));
    }

    @Test
    void getById_fromUnrelatedUser_isRejected() {
        Application application = buildApplication(10L, 20L);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> applicationService.getById(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getById_fromOwningStudent_isAllowed() {
        Application application = buildApplication(10L, 20L);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        applicationService.getById(10L, 1L);

        verify(applicationMapper).toResponse(application);
    }

    @Test
    void getById_fromOwningCompany_isAllowed() {
        Application application = buildApplication(10L, 20L);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        applicationService.getById(20L, 1L);

        verify(applicationMapper).toResponse(application);
    }

    @Test
    void updateStatus_fromAnotherCompany_isRejected() {
        Application application = buildApplication(10L, 20L);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> applicationService.updateStatus(99L, 1L, ApplicationStatus.ACCEPTED_BY_COMPANY))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void confirmByStudent_afterCompanyAccepts_confirmsMatchAndNotifiesCompanyAndAdmin() {
        Application application = buildApplication(10L, 20L);
        application.setStatus(ApplicationStatus.ACCEPTED_BY_COMPANY);
        User admin = buildUser(30L, Role.ADMIN);

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(application)).thenReturn(application);
        when(userRepository.findByRoleAndEnabledTrue(Role.ADMIN)).thenReturn(List.of(admin));

        applicationService.confirmByStudent(10L, 1L);

        verify(emailService).sendApplicationConfirmedToCompany(
                eq("company@test.com"),
                eq("Test Company"),
                eq("Alice Test"),
                eq("Stage Dev")
        );
        verify(emailService).sendMatchConfirmedToAdmin(
                eq("admin@test.com"),
                eq("Alice Test"),
                eq("Test Company"),
                eq("Stage Dev"),
                eq(1L)
        );
    }

    @Test
    void confirmByStudent_beforeCompanyAccepts_isRejected() {
        Application application = buildApplication(10L, 20L);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> applicationService.confirmByStudent(10L, 1L))
                .isInstanceOf(IllegalStateException.class);

        verify(applicationRepository, never()).save(any());
    }

    @Test
    void withdraw_fromAnotherStudent_isRejected() {
        Application application = buildApplication(10L, 20L);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> applicationService.withdraw(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(applicationRepository, never()).delete(any());
    }

    private Application buildApplication(Long studentUserId, Long companyUserId) {
        User studentUser = buildUser(studentUserId, Role.STUDENT);
        Student student = Student.builder()
                .user(studentUser)
                .firstName("Alice")
                .lastName("Test")
                .build();
        student.setId(1L);

        User companyUser = buildUser(companyUserId, Role.COMPANY);
        Company company = Company.builder()
                .user(companyUser)
                .name("Test Company")
                .build();
        company.setId(2L);

        Internship internship = Internship.builder()
                .title("Stage Dev")
                .description("Description")
                .remote(RemoteType.HYBRID)
                .company(company)
                .build();
        internship.setId(3L);

        Application application = Application.builder()
                .student(student)
                .internship(internship)
                .build();
        application.setId(1L);
        return application;
    }

    private User buildUser(Long id, Role role) {
        User user = User.builder()
                .email(role.name().toLowerCase() + "@test.com")
                .password("hash")
                .role(role)
                .build();
        user.setId(id);
        return user;
    }
}
