package be.smc.education.mystage.infrastructure.persistence;

import be.smc.education.mystage.domain.entity.SavedInternship;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SavedInternshipRepository extends JpaRepository<SavedInternship, Long> {

    boolean existsByStudentIdAndInternshipId(Long studentId, Long internshipId);

    Optional<SavedInternship> findByStudentIdAndInternshipId(Long studentId, Long internshipId);

    Page<SavedInternship> findByStudentId(Long studentId, Pageable pageable);

    void deleteByStudentIdAndInternshipId(Long studentId, Long internshipId);
}