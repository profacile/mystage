package be.smc.education.mystage.service;

import be.smc.education.mystage.api.dto.request.CreateJobAlertRequest;
import be.smc.education.mystage.application.service.impl.JobAlertServiceImpl;
import be.smc.education.mystage.domain.entity.*;
import be.smc.education.mystage.domain.enums.AlertFrequency;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.infrastructure.email.EmailService;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;
import be.smc.education.mystage.infrastructure.persistence.JobAlertRepository;
import be.smc.education.mystage.infrastructure.persistence.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mail.MailSendException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobAlertServiceTest {

    private static final ZoneId BRUSSELS = ZoneId.of("Europe/Brussels");
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-14T07:00:00Z"), BRUSSELS);
    private static final LocalDateTime NOW = LocalDateTime.now(CLOCK);

    @Mock JobAlertRepository alertRepository;
    @Mock StudentRepository studentRepository;
    @Mock InternshipRepository internshipRepository;
    @Mock EmailService emailService;

    JobAlertServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new JobAlertServiceImpl(alertRepository, studentRepository, internshipRepository, emailService, CLOCK);
    }

    @Test
    @DisplayName("create : la limite de 10 alertes est respectée")
    void create_limit() {
        Student student = student();
        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(alertRepository.countByStudentId(student.getId())).thenReturn(10L);

        assertThatThrownBy(() -> service.create(1L, request()))
                .isInstanceOf(IllegalStateException.class);
        verify(alertRepository, never()).save(any());
    }

    @Test
    @DisplayName("create : démarre à maintenant pour ne pas renvoyer les anciennes offres")
    void create_startsNow() {
        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student()));
        when(alertRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.create(1L, request());

        assertThat(response.lastSentAt()).isEqualTo(NOW);
        assertThat(response.frequency()).isEqualTo(AlertFrequency.DAILY);
        assertThat(response.keyword()).isEqualTo("java");
    }

    @Test
    @DisplayName("sendDueAlerts : envoie les nouvelles offres et avance lastSentAt")
    @SuppressWarnings("unchecked")
    void send_newOffers() {
        JobAlert alert = alert(AlertFrequency.DAILY, NOW.minusDays(1));
        when(alertRepository.findCandidatesSentBefore(any())).thenReturn(List.of(alert));
        when(internshipRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(offer()), Pageable.ofSize(10), 1));

        int sent = service.sendDueAlerts();

        assertThat(sent).isEqualTo(1);
        verify(emailService).sendJobAlert(eq("alice@test.be"), eq("Alice"), eq("java"), anyList(), eq(1L), eq("?keyword=java"));
        assertThat(alert.getLastSentAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("sendDueAlerts : rien de neuf → pas d'e-mail, lastSentAt avance quand même")
    @SuppressWarnings("unchecked")
    void send_nothingNew() {
        JobAlert alert = alert(AlertFrequency.DAILY, NOW.minusDays(1));
        when(alertRepository.findCandidatesSentBefore(any())).thenReturn(List.of(alert));
        when(internshipRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(Page.empty());

        assertThat(service.sendDueAlerts()).isZero();
        verifyNoInteractions(emailService);
        assertThat(alert.getLastSentAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("sendDueAlerts : une alerte hebdomadaire envoyée il y a 2 jours attend")
    void send_weeklyNotDue() {
        JobAlert alert = alert(AlertFrequency.WEEKLY, NOW.minusDays(2));
        when(alertRepository.findCandidatesSentBefore(any())).thenReturn(List.of(alert));

        assertThat(service.sendDueAlerts()).isZero();
        verifyNoInteractions(internshipRepository, emailService);
    }

    @Test
    @DisplayName("sendDueAlerts : échec SMTP → lastSentAt inchangé pour retenter")
    @SuppressWarnings("unchecked")
    void send_failureKeepsDate() {
        LocalDateTime before = NOW.minusDays(1);
        JobAlert alert = alert(AlertFrequency.DAILY, before);
        when(alertRepository.findCandidatesSentBefore(any())).thenReturn(List.of(alert));
        when(internshipRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(offer()), Pageable.ofSize(10), 1));
        doThrow(new MailSendException("down")).when(emailService)
                .sendJobAlert(any(), any(), any(), anyList(), anyLong(), any());

        assertThat(service.sendDueAlerts()).isZero();
        assertThat(alert.getLastSentAt()).isEqualTo(before);
    }

    private static CreateJobAlertRequest request() {
        return new CreateJobAlertRequest(" java ", null, null, null, null, null, null, null);
    }

    private static Student student() {
        User user = User.builder().email("alice@test.be").password("x").role(Role.STUDENT).build();
        user.setId(1L);
        Student student = Student.builder().user(user).firstName("Alice").lastName("Test").build();
        student.setId(5L);
        return student;
    }

    private static JobAlert alert(AlertFrequency frequency, LocalDateTime lastSentAt) {
        JobAlert alert = JobAlert.builder().student(student()).keyword("java").frequency(frequency).lastSentAt(lastSentAt).build();
        alert.setId(9L);
        return alert;
    }

    private static Internship offer() {
        Company company = Company.builder().name("ACME").build();
        Internship internship = Internship.builder().title("Dev Java").description("d").company(company).location("Liège").build();
        internship.setId(42L);
        return internship;
    }
}
