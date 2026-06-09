package be.smc.education.mystage.infrastructure.persistence;

import be.smc.education.mystage.domain.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Page<Application> findByStudentId(Long studentId, Pageable pageable);

    Page<Application> findByInternshipId(Long internshipId, Pageable pageable);

    boolean existsByStudentIdAndInternshipId(Long studentId, Long internshipId);
}
