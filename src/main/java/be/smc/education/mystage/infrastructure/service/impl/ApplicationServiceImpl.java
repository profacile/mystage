package be.smc.education.mystage.infrastructure.service.impl;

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
import be.smc.education.mystage.infrastructure.persistence.ApplicationRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.infrastructure.service.ApplicationService;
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
    private final StudentRepository studentRepository;
    private final InternshipRepository internshipRepository;
    private final ApplicationMapper applicationMapper;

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
            throw new IllegalArgumentException("Vous avez déjà postulé à ce stage");
        }

        Application application = Application.builder()
                .student(student)
                .internship(internship)
                .coverLetter(request.coverLetter())
                .cvUrl(request.cvUrl())
                .build();

        return applicationMapper.toResponse(applicationRepository.save(application));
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
        return applicationMapper.toResponse(application);
    }

    @Override
    @Transactional
    public ApplicationResponse updateStatus(Long userId, Long applicationId, ApplicationStatus newStatus) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvée avec l'ID: " + applicationId));

        application.setStatus(newStatus);
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public void withdraw(Long userId, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvée avec l'ID: " + applicationId));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException("Seule une candidature en attente peut être retirée");
        }

        applicationRepository.delete(application);
    }
}