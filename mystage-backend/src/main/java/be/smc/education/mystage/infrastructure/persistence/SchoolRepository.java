package be.smc.education.mystage.infrastructure.persistence;

import be.smc.education.mystage.domain.entity.School;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SchoolRepository extends JpaRepository<School, Long> {

    Optional<School> findByUserId(Long userId);

    Optional<School> findByJoinCodeIgnoreCase(String joinCode);

    boolean existsByJoinCode(String joinCode);
}
