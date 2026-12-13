package be.smc.education.mystage.infrastructure.persistence;

import be.smc.education.mystage.domain.entity.InternshipTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InternshipTaskRepository extends JpaRepository<InternshipTask, Long> {

    List<InternshipTask> findByApplicationIdOrderByPositionAscCreatedAtAsc(Long applicationId);

    int countByApplicationId(Long applicationId);

    List<InternshipTask> findByApplicationIdIn(java.util.Collection<Long> applicationIds);
}
