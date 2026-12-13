package be.smc.education.mystage.infrastructure.persistence;

import be.smc.education.mystage.domain.entity.Application;
import be.smc.education.mystage.domain.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStudentIdInOrderByAppliedAtDesc(Collection<Long> studentIds);

    Page<Application> findByStudentId(Long studentId, Pageable pageable);

    Page<Application> findByInternshipId(Long internshipId, Pageable pageable);

    Page<Application> findByStatusIn(Collection<ApplicationStatus> statuses, Pageable pageable);

    boolean existsByStudentIdAndInternshipId(Long studentId, Long internshipId);
}
