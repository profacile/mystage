package be.smc.education.mystage.infrastructure.persistence;

import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.enums.InternshipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InternshipRepository extends JpaRepository<Internship, Long>,
        JpaSpecificationExecutor<Internship> {  // ← pour les filtres de recherche dynamiques

    Page<Internship> findByCompanyIdAndStatus(Long companyId, InternshipStatus status, Pageable pageable);

    Page<Internship> findByCompanyId(Long companyId, Pageable pageable);
}
