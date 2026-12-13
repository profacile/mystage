package be.smc.education.mystage.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "schools")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class School extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String name;

    private String city;
    private String contactName;
    private String phone;
    private String website;

    /** Code partagé par l'école à ses étudiants pour qu'ils se rattachent. */
    @Column(nullable = false, unique = true, length = 12)
    private String joinCode;

    @OneToMany(mappedBy = "linkedSchool")
    @Builder.Default
    private List<Student> students = new ArrayList<>();
}
