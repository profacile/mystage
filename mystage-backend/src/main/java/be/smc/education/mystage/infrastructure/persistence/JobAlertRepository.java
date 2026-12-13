package be.smc.education.mystage.infrastructure.persistence;

import be.smc.education.mystage.domain.entity.JobAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface JobAlertRepository extends JpaRepository<JobAlert, Long> {

    List<JobAlert> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    Optional<JobAlert> findByIdAndStudentId(Long id, Long studentId);

    long countByStudentId(Long studentId);

    /** Candidates à l'envoi : le filtre fin par fréquence est fait en Java. */
    @Query("select a from JobAlert a join fetch a.student s join fetch s.user where a.lastSentAt < :before")
    List<JobAlert> findCandidatesSentBefore(LocalDateTime before);
}
