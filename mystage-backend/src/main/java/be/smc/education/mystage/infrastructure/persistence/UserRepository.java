package be.smc.education.mystage.infrastructure.persistence;

import be.smc.education.mystage.domain.entity.*;
import be.smc.education.mystage.domain.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByResetToken(String resetToken);

    List<User> findByRoleAndEnabledTrue(Role role);
}
