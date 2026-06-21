package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.request.ApplyRequest;
import be.smc.education.mystage.api.dto.response.ApplicationResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.api.mapper.ApplicationMapper;
import be.smc.education.mystage.domain.entity.Application;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.domain.enums.ApplicationStatus;
import be.smc.education.mystage.domain.enums.InternshipStatus;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.email.EmailService;
import be.smc.education.mystage.infrastructure.persistence.ApplicationRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.application.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository     studentRepository;
    private final InternshipRepository  internshipRepository;
    private final ApplicationMapper     applicationMapper;
    private final EmailService          emailService;

    @Override
    @Transactional
    public ApplicationResponse apply(Long userId, Long internshipId, ApplyRequest request) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil étudiant non trouvé pour l'utilisateur: " + userId));

        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stage non trouvé avec l'ID: " + internshipId));

        if (internship.getStatus() != InternshipStatus.PUBLISHED) {
            throw new IllegalStateException("Ce stage n'accepte plus de candidatures");
        }

        if (applicationRepository.existsByStudentIdAndInternshipId(student.getId(), internshipId)) {
            throw new IllegalStateException("Vous avez déjà postulé à ce stage");
        }

        Application application = Application.builder()
                .student(student)
                .internship(internship)
                .coverLetter(request.coverLetter())
                .cvUrl(request.cvUrl())
                .build();

        Application saved = applicationRepository.save(application);

        // Email à l'entreprise : nouvelle candidature reçue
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
                        "Profil étudiant non trouvé pour l'utilisateur: " + userId));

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
                        "Stage non trouvé avec l'ID: " + internshipId));

        if (!isOwnedByCompanyUser(internship, userId)) {
            throw new ResourceNotFoundException("Stage non trouvé avec l'ID: " + internshipId);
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
                        "Candidature non trouvée avec l'ID: " + applicationId));

        if (!isOwnedByStudentUser(application, userId)
                && !isOwnedByCompanyUser(application.getInternship(), userId)) {
            throw new ResourceNotFoundException(
                    "Candidature non trouvée avec l'ID: " + applicationId);
        }

        return applicationMapper.toResponse(application);
    }

    @Override
    @Transactional
    public ApplicationResponse updateStatus(Long userId, Long applicationId, ApplicationStatus newStatus) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvée avec l'ID: " + applicationId));

        if (!isOwnedByCompanyUser(application.getInternship(), userId)) {
            throw new ResourceNotFoundException(
                    "Candidature non trouvée avec l'ID: " + applicationId);
        }

        application.setStatus(newStatus);
        Application saved = applicationRepository.save(application);

        // ✅ Email à l'étudiant selon le statut
        String studentEmail     = application.getStudent().getUser().getEmail();
        String studentName      = application.getStudent().getFirstName() + " " + application.getStudent().getLastName();
        String companyName      = application.getInternship().getCompany().getName();
        String internshipTitle  = application.getInternship().getTitle();

        if (newStatus == ApplicationStatus.ACCEPTED) {
            emailService.sendApplicationAccepted(studentEmail, studentName, companyName, internshipTitle);
        } else if (newStatus == ApplicationStatus.REJECTED) {
            emailService.sendApplicationRejected(studentEmail, studentName, companyName, internshipTitle);
        }

        return applicationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void withdraw(Long userId, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvée avec l'ID: " + applicationId));

        if (!isOwnedByStudentUser(application, userId)) {
            throw new ResourceNotFoundException(
                    "Candidature non trouvée avec l'ID: " + applicationId);
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException("Seule une candidature en attente peut être retirée");
        }

        applicationRepository.delete(application);
    }

    private boolean isOwnedByStudentUser(Application application, Long userId) {
        return application.getStudent().getUser().getId().equals(userId);
    }

    private boolean isOwnedByCompanyUser(Internship internship, Long userId) {
        return internship.getCompany().getUser().getId().equals(userId);
    }
}
