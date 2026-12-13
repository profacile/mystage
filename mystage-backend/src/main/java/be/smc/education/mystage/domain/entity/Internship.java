package be.smc.education.mystage.domain.entity;

import be.smc.education.mystage.domain.enums.InternshipStatus;
import be.smc.education.mystage.domain.enums.RemoteType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "internships")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Internship extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RemoteType remote;

    private LocalDate startDate;

    private Integer durationWeeks;

    private String sector;

    @ElementCollection
    @CollectionTable(name = "internship_skills", joinColumns = @JoinColumn(name = "internship_id"))
    @Column(name = "skill")
    @Builder.Default
    private List<String> requiredSkills = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private InternshipStatus status = InternshipStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "internship_type", nullable = false)
    @Builder.Default
    private be.smc.education.mystage.domain.enums.InternshipType internshipType =
            be.smc.education.mystage.domain.enums.InternshipType.ACADEMIC;

    @Column(nullable = false)
    @Builder.Default
    private Boolean paid = false;

    /** Indemnité mensuelle brute en euros, facultative. */
    private Integer monthlyCompensation;

    /** Date de (dernière) publication : sert aux alertes e-mail. */
    private java.time.LocalDateTime publishedAt;

    @OneToMany(mappedBy = "internship", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Application> applications = new ArrayList<>();
}