package be.smc.education.mystage.domain.entity;

import be.smc.education.mystage.domain.enums.ApplicationStatus;
import be.smc.education.mystage.domain.enums.ApplicationAdminStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "applications",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_application_student_internship",
                columnNames = {"student_id", "internship_id"}  // un étudiant ne peut postuler qu'une fois par offre
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    @Column(columnDefinition = "TEXT")
    private String coverLetter;

    private String cvUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApplicationAdminStatus adminStatus = ApplicationAdminStatus.NOT_STARTED;

    @Column(columnDefinition = "TEXT")
    private String adminNotes;

    private String conventionUrl;

    private String companyCompletedConventionUrl;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime appliedAt = LocalDateTime.now();
}
