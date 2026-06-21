package be.smc.education.mystage.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "saved_internships",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "internship_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedInternship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;
}