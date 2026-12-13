package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.request.UpdateSchoolRequest;
import be.smc.education.mystage.api.dto.response.InternshipTaskResponse;
import be.smc.education.mystage.api.dto.response.SchoolApplicationDetailResponse;
import be.smc.education.mystage.api.dto.response.SchoolApplicationResponse;
import be.smc.education.mystage.api.dto.response.SchoolResponse;
import be.smc.education.mystage.api.dto.response.SchoolStudentResponse;
import be.smc.education.mystage.application.service.SchoolService;
import be.smc.education.mystage.domain.entity.Application;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.InternshipTask;
import be.smc.education.mystage.domain.entity.School;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.domain.enums.InternshipTaskStatus;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.ApplicationRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipTaskRepository;
import be.smc.education.mystage.infrastructure.persistence.SchoolRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SchoolServiceImpl implements SchoolService {

    /** Sans caractères ambigus (0/O, 1/I/L) pour être dicté ou recopié facilement. */
    private static final String CODE_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SchoolRepository schoolRepository;
    private final StudentRepository studentRepository;
    private final ApplicationRepository applicationRepository;
    private final InternshipTaskRepository taskRepository;

    @Override
    public SchoolResponse getMyProfile(Long userId) {
        return toResponse(findByUser(userId));
    }

    @Override
    @Transactional
    public SchoolResponse updateProfile(Long userId, UpdateSchoolRequest request) {
        School school = findByUser(userId);
        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new IllegalArgumentException("Le nom de l'établissement est obligatoire");
            }
            school.setName(request.name().trim());
        }
        if (request.city() != null) school.setCity(clean(request.city()));
        if (request.contactName() != null) school.setContactName(clean(request.contactName()));
        if (request.phone() != null) school.setPhone(clean(request.phone()));
        if (request.website() != null) school.setWebsite(clean(request.website()));
        return toResponse(schoolRepository.save(school));
    }

    @Override
    @Transactional
    public SchoolResponse regenerateJoinCode(Long userId) {
        School school = findByUser(userId);
        school.setJoinCode(generateUniqueJoinCode());
        return toResponse(schoolRepository.save(school));
    }

    @Override
    public List<SchoolStudentResponse> getMyStudents(Long userId) {
        School school = findByUser(userId);
        List<Student> students = studentRepository.findByLinkedSchoolIdOrderByLastNameAscFirstNameAsc(school.getId());
        if (students.isEmpty()) {
            return List.of();
        }

        List<Application> applications = applicationRepository.findByStudentIdInOrderByAppliedAtDesc(
                students.stream().map(Student::getId).toList());
        Map<Long, List<InternshipTask>> tasksByApplication = applications.isEmpty()
                ? Map.of()
                : taskRepository.findByApplicationIdIn(applications.stream().map(Application::getId).toList())
                        .stream()
                        .collect(Collectors.groupingBy(t -> t.getApplication().getId()));
        Map<Long, List<Application>> applicationsByStudent = applications.stream()
                .collect(Collectors.groupingBy(a -> a.getStudent().getId()));

        return students.stream()
                .map(student -> new SchoolStudentResponse(
                        student.getId(),
                        student.getFirstName(),
                        student.getLastName(),
                        student.getUser().getEmail(),
                        student.getFieldOfStudy(),
                        student.getGraduationYear(),
                        student.getCvUrl(),
                        applicationsByStudent.getOrDefault(student.getId(), List.of()).stream()
                                .map(a -> toApplicationResponse(a, tasksByApplication.getOrDefault(a.getId(), List.of())))
                                .toList()))
                .toList();
    }

    @Override
    public SchoolApplicationDetailResponse getStudentApplication(Long userId, Long applicationId) {
        School school = findByUser(userId);
        Application application = applicationRepository.findById(applicationId)
                .filter(a -> belongsTo(a.getStudent(), school))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Candidature non trouvée avec l'ID: " + applicationId));

        List<InternshipTask> tasks = taskRepository.findByApplicationIdOrderByPositionAscCreatedAtAsc(applicationId);
        Student student = application.getStudent();
        return new SchoolApplicationDetailResponse(
                toApplicationResponse(application, tasks),
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getUser().getEmail(),
                application.getInternship().getCompany().getUser().getEmail(),
                application.getConventionUrl(),
                application.getCompanyCompletedConventionUrl(),
                tasks.stream().map(this::toTaskResponse).toList()
        );
    }

    @Override
    @Transactional
    public void removeStudent(Long userId, Long studentId) {
        School school = findByUser(userId);
        Student student = studentRepository.findById(studentId)
                .filter(s -> belongsTo(s, school))
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant non trouvé avec l'ID: " + studentId));
        student.setLinkedSchool(null);
        studentRepository.save(student);
    }

    @Override
    public String generateUniqueJoinCode() {
        for (int attempt = 0; attempt < 20; attempt++) {
            StringBuilder code = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                code.append(CODE_ALPHABET.charAt(RANDOM.nextInt(CODE_ALPHABET.length())));
            }
            if (!schoolRepository.existsByJoinCode(code.toString())) {
                return code.toString();
            }
        }
        throw new IllegalStateException("Impossible de générer un code école unique");
    }

    private School findByUser(Long userId) {
        return schoolRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil école non trouvé pour l'utilisateur: " + userId));
    }

    private boolean belongsTo(Student student, School school) {
        return student.getLinkedSchool() != null
                && Objects.equals(student.getLinkedSchool().getId(), school.getId());
    }

    private SchoolResponse toResponse(School school) {
        return new SchoolResponse(
                school.getId(),
                school.getUser().getEmail(),
                school.getName(),
                school.getCity(),
                school.getContactName(),
                school.getPhone(),
                school.getWebsite(),
                school.getJoinCode(),
                studentRepository.countByLinkedSchoolId(school.getId())
        );
    }

    private SchoolApplicationResponse toApplicationResponse(Application application, List<InternshipTask> tasks) {
        Internship internship = application.getInternship();
        return new SchoolApplicationResponse(
                application.getId(),
                internship.getId(),
                internship.getTitle(),
                internship.getCompany().getName(),
                internship.getLocation(),
                internship.getStartDate(),
                internship.getDurationWeeks(),
                application.getStatus(),
                application.getAdminStatus(),
                application.getConventionUrl() != null,
                application.getCompanyCompletedConventionUrl() != null,
                tasks.size(),
                (int) tasks.stream().filter(t -> t.getStatus() == InternshipTaskStatus.APPROVED).count(),
                (int) tasks.stream().filter(t -> t.getStatus() == InternshipTaskStatus.SUBMITTED).count(),
                application.getAppliedAt()
        );
    }

    private InternshipTaskResponse toTaskResponse(InternshipTask task) {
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

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
