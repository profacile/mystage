package be.smc.education.mystage.domain.entity;

import be.smc.education.mystage.domain.enums.AlertFrequency;
import be.smc.education.mystage.domain.enums.InternshipType;
import be.smc.education.mystage.domain.enums.RemoteType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobAlert extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    private String keyword;
    private String sector;
    private String location;

    @Enumerated(EnumType.STRING)
    private RemoteType remote;

    @Enumerated(EnumType.STRING)
    private InternshipType internshipType;

    @Column(nullable = false)
    @Builder.Default
    private boolean paidOnly = false;

    private Integer maxDurationWeeks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AlertFrequency frequency = AlertFrequency.DAILY;

    /** Seules les offres publiées après cette date sont envoyées. */
    @Column(nullable = false)
    private LocalDateTime lastSentAt;
}
