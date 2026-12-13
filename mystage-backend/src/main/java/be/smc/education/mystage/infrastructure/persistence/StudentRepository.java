package be.smc.education.mystage.infrastructure.persistence;

import be.smc.education.mystage.domain.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    List<Student> findByLinkedSchoolIdOrderByLastNameAscFirstNameAsc(Long schoolId);

    long countByLinkedSchoolId(Long schoolId);
}
