package be.smc.education.mystage.domain.entity;

import be.smc.education.mystage.domain.enums.InternshipTaskStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "internship_tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternshipTask extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String expectedDeliverable;

    private LocalDate dueDate;

    @Column(nullable = false)
    @Builder.Default
    private Integer position = 0;

    private String deliverableUrl;

    @Column(columnDefinition = "TEXT")
    private String studentComment;

    @Column(columnDefinition = "TEXT")
    private String reviewComment;

    private LocalDateTime submittedAt;

    private LocalDateTime reviewedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private InternshipTaskStatus status = InternshipTaskStatus.PLANNED;
}
