package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.request.CreateJobAlertRequest;
import be.smc.education.mystage.api.dto.request.InternshipSearchRequest;
import be.smc.education.mystage.api.dto.response.JobAlertResponse;
import be.smc.education.mystage.application.service.JobAlertService;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.JobAlert;
import be.smc.education.mystage.domain.entity.Student;
import be.smc.education.mystage.domain.enums.AlertFrequency;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.email.EmailService;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;
import be.smc.education.mystage.infrastructure.persistence.JobAlertRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import be.smc.education.mystage.infrastructure.persistence.spec.InternshipSpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobAlertServiceImpl implements JobAlertService {

    static final int MAX_ALERTS_PER_STUDENT = 10;
    static final int MAX_OFFERS_PER_EMAIL = 10;

    private final JobAlertRepository alertRepository;
    private final StudentRepository studentRepository;
    private final InternshipRepository internshipRepository;
    private final EmailService emailService;
    private final Clock clock;

    @Override
    public List<JobAlertResponse> getMyAlerts(Long userId) {
        return alertRepository.findByStudentIdOrderByCreatedAtDesc(findStudent(userId).getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public JobAlertResponse create(Long userId, CreateJobAlertRequest request) {
        Student student = findStudent(userId);
        if (alertRepository.countByStudentId(student.getId()) >= MAX_ALERTS_PER_STUDENT) {
            throw new IllegalStateException("Vous avez atteint la limite de " + MAX_ALERTS_PER_STUDENT + " alertes");
        }
        JobAlert alert = JobAlert.builder()
                .student(student)
                .keyword(clean(request.keyword()))
                .sector(clean(request.sector()))
                .location(clean(request.location()))
                .remote(request.remote())
                .internshipType(request.internshipType())
                .paidOnly(Boolean.TRUE.equals(request.paidOnly()))
                .maxDurationWeeks(request.maxDurationWeeks())
                .frequency(request.frequency() == null ? AlertFrequency.DAILY : request.frequency())
                // Seules les offres publiées à partir de maintenant seront envoyées
                .lastSentAt(LocalDateTime.now(clock))
                .build();
        return toResponse(alertRepository.save(alert));
    }

    @Override
    @Transactional
    public void delete(Long userId, Long alertId) {
        JobAlert alert = alertRepository.findByIdAndStudentId(alertId, findStudent(userId).getId())
                .orElseThrow(() -> new ResourceNotFoundException("Alerte non trouvée avec l'ID: " + alertId));
        alertRepository.delete(alert);
    }

    @Override
    @Transactional
    public int sendDueAlerts() {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime earliestInterval = now.minus(AlertFrequency.DAILY.interval());
        int sent = 0;

        for (JobAlert alert : alertRepository.findCandidatesSentBefore(earliestInterval)) {
            if (alert.getLastSentAt().isAfter(now.minus(alert.getFrequency().interval()))) {
                continue; // alerte hebdomadaire pas encore due
            }
            try {
                if (sendAlert(alert)) sent++;
                alert.setLastSentAt(now);
            } catch (RuntimeException e) {
                // On ne touche pas à lastSentAt : nouvel essai au prochain passage
                log.error("Échec de l'envoi de l'alerte {} : {}", alert.getId(), e.getMessage());
            }
        }
        return sent;
    }

    /** @return true si un e-mail a été envoyé (au moins une nouvelle offre). */
    private boolean sendAlert(JobAlert alert) {
        Page<Internship> offers = internshipRepository.findAll(
                InternshipSpecifications.publishedMatching(toSearch(alert))
                        .and(InternshipSpecifications.publishedAfter(alert.getLastSentAt())),
                PageRequest.of(0, MAX_OFFERS_PER_EMAIL, Sort.by(Sort.Direction.DESC, "publishedAt")));
        if (offers.isEmpty()) {
            return false;
        }
        Student student = alert.getStudent();
        List<EmailService.AlertOffer> items = offers.getContent().stream()
                .map(i -> new EmailService.AlertOffer(i.getId(), i.getTitle(), i.getCompany().getName(), i.getLocation()))
                .toList();
        emailService.sendJobAlert(student.getUser().getEmail(), student.getFirstName(), label(alert),
                items, offers.getTotalElements(), searchQuery(alert));
        return true;
    }

    static InternshipSearchRequest toSearch(JobAlert alert) {
        return new InternshipSearchRequest(alert.getKeyword(), null, alert.getSector(), alert.getLocation(),
                alert.getRemote(), alert.getInternshipType(), alert.isPaidOnly(), alert.getMaxDurationWeeks());
    }

    /** Résumé lisible : « java · Liège · rémunéré ». */
    static String label(JobAlert alert) {
        List<String> parts = new ArrayList<>();
        if (alert.getKeyword() != null) parts.add(alert.getKeyword());
        if (alert.getSector() != null) parts.add(alert.getSector());
        if (alert.getLocation() != null) parts.add(alert.getLocation());
        if (alert.getInternshipType() != null) parts.add(switch (alert.getInternshipType()) {
            case ACADEMIC -> "stage académique";
            case PROFESSIONAL -> "stage professionnel";
            case WORK_STUDY -> "alternance";
        });
        if (alert.isPaidOnly()) parts.add("rémunéré");
        if (alert.getMaxDurationWeeks() != null) parts.add("≤ " + alert.getMaxDurationWeeks() + " semaines");
        return parts.isEmpty() ? "toutes les offres" : String.join(" · ", parts);
    }

    /** Paramètres compris par la page /internships du frontend. */
    static String searchQuery(JobAlert alert) {
        UriComponentsBuilder b = UriComponentsBuilder.newInstance();
        if (alert.getKeyword() != null) b.queryParam("keyword", alert.getKeyword());
        if (alert.getSector() != null) b.queryParam("sector", alert.getSector());
        if (alert.getLocation() != null) b.queryParam("location", alert.getLocation());
        if (alert.getInternshipType() != null) b.queryParam("type", alert.getInternshipType().name());
        if (alert.isPaidOnly()) b.queryParam("paid", "true");
        return b.encode().build().toUriString();
    }

    private Student findStudent(Long userId) {
        return studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profil étudiant non trouvé pour l'utilisateur: " + userId));
    }

    private JobAlertResponse toResponse(JobAlert a) {
        return new JobAlertResponse(a.getId(), a.getKeyword(), a.getSector(), a.getLocation(), a.getRemote(),
                a.getInternshipType(), a.isPaidOnly(), a.getMaxDurationWeeks(), a.getFrequency(),
                a.getLastSentAt(), a.getCreatedAt());
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
