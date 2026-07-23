package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.request.CreateInternshipTaskRequest;
import be.smc.education.mystage.api.dto.request.ReviewInternshipTaskRequest;
import be.smc.education.mystage.api.dto.request.SubmitInternshipTaskRequest;
import be.smc.education.mystage.api.dto.response.InternshipTaskResponse;
import be.smc.education.mystage.application.service.InternshipTaskService;
import be.smc.education.mystage.domain.entity.Application;
import be.smc.education.mystage.domain.entity.InternshipTask;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.ApplicationStatus;
import be.smc.education.mystage.domain.enums.InternshipTaskStatus;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.ApplicationRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipTaskRepository;
import be.smc.education.mystage.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InternshipTaskServiceImpl implements InternshipTaskService {

    private final InternshipTaskRepository taskRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    @Override
    public List<InternshipTaskResponse> getTasks(Long userId, Long applicationId) {
        Application application = findVisibleApplication(userId, applicationId);
        return taskRepository.findByApplicationIdOrderByPositionAscCreatedAtAsc(application.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public InternshipTaskResponse createTask(Long userId, Long applicationId, CreateInternshipTaskRequest request) {
        Application application = findApplicationForCompany(userId, applicationId);
        ensureMatchConfirmed(application);
        validateTitle(request.title());

        InternshipTask task = InternshipTask.builder()
                .application(application)
                .title(request.title().trim())
                .description(clean(request.description()))
                .expectedDeliverable(clean(request.expectedDeliverable()))
                .dueDate(request.dueDate())
                .position(taskRepository.countByApplicationId(applicationId) + 1)
                .build();

        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public InternshipTaskResponse submitTask(Long userId, Long taskId, SubmitInternshipTaskRequest request) {
        InternshipTask task = findTask(taskId);
        if (!isOwnedByStudentUser(task.getApplication(), userId)) {
            throw new ResourceNotFoundException("Tache de stage non trouvee avec l'ID: " + taskId);
        }
        ensureMatchConfirmed(task.getApplication());
        if (request.deliverableUrl() == null || request.deliverableUrl().isBlank()) {
            throw new IllegalArgumentException("Un livrable est obligatoire");
        }

        task.setDeliverableUrl(request.deliverableUrl().trim());
        task.setStudentComment(clean(request.studentComment()));
        task.setSubmittedAt(LocalDateTime.now());
        task.setReviewedAt(null);
        task.setReviewComment(null);
        task.setStatus(InternshipTaskStatus.SUBMITTED);

        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public InternshipTaskResponse reviewTask(Long userId, Long taskId, ReviewInternshipTaskRequest request) {
        InternshipTask task = findTask(taskId);
        if (!isOwnedByCompanyUser(task.getApplication(), userId)) {
            throw new ResourceNotFoundException("Tache de stage non trouvee avec l'ID: " + taskId);
        }
        ensureMatchConfirmed(task.getApplication());
        if (request.status() != InternshipTaskStatus.APPROVED
                && request.status() != InternshipTaskStatus.CHANGES_REQUESTED) {
            throw new IllegalStateException("Le maitre de stage peut uniquement valider ou demander une reprise");
        }
        if (task.getStatus() != InternshipTaskStatus.SUBMITTED
                && task.getStatus() != InternshipTaskStatus.CHANGES_REQUESTED
                && task.getStatus() != InternshipTaskStatus.APPROVED) {
            throw new IllegalStateException("Aucun livrable n'a encore ete depose pour cette tache");
        }

        task.setStatus(request.status());
        task.setReviewComment(clean(request.reviewComment()));
        task.setReviewedAt(LocalDateTime.now());

        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public void deleteTask(Long userId, Long taskId) {
        InternshipTask task = findTask(taskId);
        if (!isOwnedByCompanyUser(task.getApplication(), userId)) {
            throw new ResourceNotFoundException("Tache de stage non trouvee avec l'ID: " + taskId);
        }
        taskRepository.delete(task);
    }

    private Application findVisibleApplication(Long userId, Long applicationId) {
        Application application = findApplication(applicationId);
        if (!isOwnedByStudentUser(application, userId)
                && !isOwnedByCompanyUser(application, userId)
                && !isAdminUser(userId)) {
            throw new ResourceNotFoundException("Candidature non trouvee avec l'ID: " + applicationId);
        }
        return application;
    }

    private Application findApplicationForCompany(Long userId, Long applicationId) {
        Application application = findApplication(applicationId);
        if (!isOwnedByCompanyUser(application, userId)) {
            throw new ResourceNotFoundException("Candidature non trouvee avec l'ID: " + applicationId);
        }
        return application;
    }

    private Application findApplication(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvee avec l'ID: " + applicationId));
    }

    private InternshipTask findTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tache de stage non trouvee avec l'ID: " + taskId));
    }

    private void ensureMatchConfirmed(Application application) {
        if (application.getStatus() != ApplicationStatus.MATCH_CONFIRMED) {
            throw new IllegalStateException("Le suivi de stage est disponible uniquement apres confirmation du match");
        }
    }

    private boolean isOwnedByStudentUser(Application application, Long userId) {
        return application.getStudent().getUser().getId().equals(userId);
    }

    private boolean isOwnedByCompanyUser(Application application, Long userId) {
        return application.getInternship().getCompany().getUser().getId().equals(userId);
    }

    private boolean isAdminUser(Long userId) {
        return userRepository.findById(userId)
                .map(User::getRole)
                .filter(Role.ADMIN::equals)
                .isPresent();
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Le titre de la tache est obligatoire");
        }
        if (title.length() > 160) {
            throw new IllegalArgumentException("Le titre de la tache est trop long");
        }
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private InternshipTaskResponse toResponse(InternshipTask task) {
        return new InternshipTaskResponse(
                task.getId(),
                task.getApplication().getId(),
                task.getTitle(),
                task.getDescription(),
                task.getExpectedDeliverable(),
                task.getDueDate(),
                task.getPosition(),
                task.getDeliverableUrl(),
                task.getStudentComment(),
                task.getReviewComment(),
                task.getSubmittedAt(),
                task.getReviewedAt(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
