package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.request.ApplyRequest;
import be.smc.education.mystage.api.dto.request.UpdateApplicationAdminRequest;
import be.smc.education.mystage.api.dto.request.UpdateConventionRequest;
import be.smc.education.mystage.api.dto.response.ApplicationResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.api.mapper.ApplicationMapper;
import be.smc.education.mystage.application.service.ApplicationService;
import be.smc.education.mystage.domain.entity.Application;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.ApplicationStatus;
import be.smc.education.mystage.domain.enums.InternshipStatus;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.email.EmailService;
import be.smc.education.mystage.infrastructure.persistence.ApplicationRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationServiceImpl implements ApplicationService {

    private static final List<ApplicationStatus> ADMIN_TRACKED_STATUSES = List.of(
            ApplicationStatus.MATCH_CONFIRMED
    );

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final InternshipRepository internshipRepository;
    private final UserRepository userRepository;
    private final ApplicationMapper applicationMapper;
    private final EmailService emailService;

    @Override
    @Transactional
    public ApplicationResponse apply(Long userId, Long internshipId, ApplyRequest request) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil etudiant non trouve pour l'utilisateur: " + userId));

        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stage non trouve avec l'ID: " + internshipId));

        if (internship.getStatus() != InternshipStatus.PUBLISHED) {
            throw new IllegalStateException("Ce stage n'accepte plus de candidatures");
        }

        if (applicationRepository.existsByStudentIdAndInternshipId(student.getId(), internshipId)) {
            throw new IllegalStateException("Vous avez deja postule a ce stage");
        }

        Application application = Application.builder()
                .student(student)
                .internship(internship)
                .coverLetter(request.coverLetter())
                .cvUrl(request.cvUrl())
                .build();

        Application saved = applicationRepository.save(application);

        emailService.sendNewApplicationToCompany(
                internship.getCompany().getUser().getEmail(),
                internship.getCompany().getName(),
                student.getFirstName() + " " + student.getLastName(),
                internship.getTitle()
        );

        return applicationMapper.toResponse(saved);
    }

    @Override
    public PageResponse<ApplicationResponse> getMyApplications(Long userId, int page, int size) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil etudiant non trouve pour l'utilisateur: " + userId));

        Pageable pageable = PageRequest.of(page, size);
        return PageResponse.from(
                applicationRepository.findByStudentId(student.getId(), pageable)
                        .map(applicationMapper::toResponse)
        );
    }

    @Override
    public PageResponse<ApplicationResponse> getApplicationsForInternship(Long userId, Long internshipId, int page, int size) {
        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stage non trouve avec l'ID: " + internshipId));

        if (!isOwnedByCompanyUser(internship, userId)) {
            throw new ResourceNotFoundException("Stage non trouve avec l'ID: " + internshipId);
        }

        Pageable pageable = PageRequest.of(page, size);
        return PageResponse.from(
                applicationRepository.findByInternshipId(internship.getId(), pageable)
                        .map(applicationMapper::toResponse)
        );
    }

    @Override
    public ApplicationResponse getById(Long userId, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvee avec l'ID: " + applicationId));

        if (!isOwnedByStudentUser(application, userId)
                && !isOwnedByCompanyUser(application.getInternship(), userId)
                && !isAdminUser(userId)) {
            throw new ResourceNotFoundException(
                    "Candidature non trouvee avec l'ID: " + applicationId);
        }

        return applicationMapper.toResponse(application);
    }

    @Override
    public PageResponse<ApplicationResponse> getAdminMatches(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return PageResponse.from(
                applicationRepository.findByStatusIn(ADMIN_TRACKED_STATUSES, pageable)
                        .map(applicationMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public ApplicationResponse updateStatus(Long userId, Long applicationId, ApplicationStatus newStatus) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvee avec l'ID: " + applicationId));

        if (!isOwnedByCompanyUser(application.getInternship(), userId)) {
            throw new ResourceNotFoundException(
                    "Candidature non trouvee avec l'ID: " + applicationId);
        }

        if (newStatus != ApplicationStatus.REVIEWED
                && newStatus != ApplicationStatus.ACCEPTED_BY_COMPANY
                && newStatus != ApplicationStatus.REJECTED) {
            throw new IllegalStateException("Statut non autorise pour une entreprise");
        }

        if (application.getStatus() == ApplicationStatus.MATCH_CONFIRMED
                || application.getStatus() == ApplicationStatus.DECLINED_BY_STUDENT) {
            throw new IllegalStateException("Cette candidature ne peut plus etre modifiee par l'entreprise");
        }

        application.setStatus(newStatus);
        Application saved = applicationRepository.save(application);

        String studentEmail = application.getStudent().getUser().getEmail();
        String studentName = application.getStudent().getFirstName() + " " + application.getStudent().getLastName();
        String companyName = application.getInternship().getCompany().getName();
        String internshipTitle = application.getInternship().getTitle();

        if (newStatus == ApplicationStatus.ACCEPTED_BY_COMPANY) {
            emailService.sendApplicationAccepted(studentEmail, studentName, companyName, internshipTitle);
        } else if (newStatus == ApplicationStatus.REJECTED) {
            emailService.sendApplicationRejected(studentEmail, studentName, companyName, internshipTitle);
        }

        return applicationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ApplicationResponse confirmByStudent(Long userId, Long applicationId) {
        Application application = findOwnedStudentApplication(userId, applicationId);

        if (application.getStatus() != ApplicationStatus.ACCEPTED_BY_COMPANY) {
            throw new IllegalStateException("Seule une candidature acceptee par l'entreprise peut etre confirmee");
        }

        application.setStatus(ApplicationStatus.MATCH_CONFIRMED);
        Application saved = applicationRepository.save(application);

        String studentName = application.getStudent().getFirstName() + " " + application.getStudent().getLastName();
        String companyEmail = application.getInternship().getCompany().getUser().getEmail();
        String companyName = application.getInternship().getCompany().getName();
        String internshipTitle = application.getInternship().getTitle();

        emailService.sendApplicationConfirmedToCompany(companyEmail, companyName, studentName, internshipTitle);
        userRepository.findByRoleAndEnabledTrue(Role.ADMIN).forEach(admin ->
                emailService.sendMatchConfirmedToAdmin(
                        admin.getEmail(),
                        studentName,
                        companyName,
                        internshipTitle,
                        saved.getId()
                )
        );

        return applicationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ApplicationResponse declineByStudent(Long userId, Long applicationId) {
        Application application = findOwnedStudentApplication(userId, applicationId);

        if (application.getStatus() != ApplicationStatus.ACCEPTED_BY_COMPANY) {
            throw new IllegalStateException("Seule une candidature acceptee par l'entreprise peut etre declinee");
        }

        application.setStatus(ApplicationStatus.DECLINED_BY_STUDENT);
        Application saved = applicationRepository.save(application);

        emailService.sendApplicationDeclinedToCompany(
                application.getInternship().getCompany().getUser().getEmail(),
                application.getInternship().getCompany().getName(),
                application.getStudent().getFirstName() + " " + application.getStudent().getLastName(),
                application.getInternship().getTitle()
        );

        return applicationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ApplicationResponse updateAdminFollowUp(Long applicationId, UpdateApplicationAdminRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvee avec l'ID: " + applicationId));

        if (application.getStatus() != ApplicationStatus.MATCH_CONFIRMED) {
            throw new IllegalStateException("Le suivi administratif est disponible uniquement pour un match confirme");
        }

        if (request.adminStatus() != null) {
            application.setAdminStatus(request.adminStatus());
        }
        application.setAdminNotes(request.adminNotes());

        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public ApplicationResponse uploadStudentConvention(Long userId, Long applicationId, UpdateConventionRequest request) {
        Application application = findOwnedStudentApplication(userId, applicationId);
        ensureMatchConfirmed(application);
        validateConventionUrl(request.conventionUrl());

        application.setConventionUrl(request.conventionUrl().trim());
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public ApplicationResponse uploadCompanyConvention(Long userId, Long applicationId, UpdateConventionRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvee avec l'ID: " + applicationId));

        if (!isOwnedByCompanyUser(application.getInternship(), userId)) {
            throw new ResourceNotFoundException(
                    "Candidature non trouvee avec l'ID: " + applicationId);
        }
        ensureMatchConfirmed(application);
        validateConventionUrl(request.conventionUrl());

        application.setCompanyCompletedConventionUrl(request.conventionUrl().trim());
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public void withdraw(Long userId, Long applicationId) {
        Application application = findOwnedStudentApplication(userId, applicationId);

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException("Seule une candidature en attente peut etre retiree");
        }

        applicationRepository.delete(application);
    }

    private boolean isOwnedByStudentUser(Application application, Long userId) {
        return application.getStudent().getUser().getId().equals(userId);
    }

    private boolean isOwnedByCompanyUser(Internship internship, Long userId) {
        return internship.getCompany().getUser().getId().equals(userId);
    }

    private boolean isAdminUser(Long userId) {
        return userRepository.findById(userId)
                .map(User::getRole)
                .filter(Role.ADMIN::equals)
                .isPresent();
    }

    private Application findOwnedStudentApplication(Long userId, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvee avec l'ID: " + applicationId));

        if (!isOwnedByStudentUser(application, userId)) {
            throw new ResourceNotFoundException(
                    "Candidature non trouvee avec l'ID: " + applicationId);
        }

        return application;
    }

    private void ensureMatchConfirmed(Application application) {
        if (application.getStatus() != ApplicationStatus.MATCH_CONFIRMED) {
            throw new IllegalStateException("Les documents de stage sont disponibles uniquement apres confirmation du match");
        }
    }

    private void validateConventionUrl(String conventionUrl) {
        if (conventionUrl == null || conventionUrl.isBlank()) {
            throw new IllegalArgumentException("Le document de convention est obligatoire");
        }
        if (!conventionUrl.startsWith("/api/v1/files/") && !conventionUrl.startsWith("https://") && !conventionUrl.startsWith("http://")) {
            throw new IllegalArgumentException("URL de document invalide");
        }
    }
}
