package be.smc.education.mystage.infrastructure.persistence.spec;

import be.smc.education.mystage.api.dto.request.InternshipSearchRequest;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.enums.InternshipStatus;
import be.smc.education.mystage.domain.enums.InternshipType;
import be.smc.education.mystage.domain.enums.RemoteType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

/** Filtres de recherche d'offres, partagés par la recherche et les alertes e-mail. */
public final class InternshipSpecifications {

    private InternshipSpecifications() {
    }

    /** Offres publiées correspondant à tous les filtres renseignés. */
    public static Specification<Internship> publishedMatching(InternshipSearchRequest filters) {
        return hasStatus(InternshipStatus.PUBLISHED)
                .and(hasKeyword(filters.keyword()))
                .and(hasCompany(filters.company()))
                .and(hasSector(filters.sector()))
                .and(hasLocation(filters.location()))
                .and(hasRemote(filters.remote()))
                .and(hasType(filters.internshipType()))
                .and(isPaidOnly(filters.paidOnly()))
                .and(hasMaxDuration(filters.maxDurationWeeks()));
    }

    public static Specification<Internship> publishedAfter(LocalDateTime since) {
        return (root, query, cb) -> cb.greaterThan(root.get("publishedAt"), since);
    }

    public static Specification<Internship> hasStatus(InternshipStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private static Specification<Internship> hasKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return null;
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), pattern),
                cb.like(cb.lower(root.get("description")), pattern)
        );
    }

    private static Specification<Internship> hasSector(String sector) {
        if (sector == null || sector.isBlank()) return null;
        List<String> aliases = sectorAliases(sector);
        return (root, query, cb) -> cb.lower(root.get("sector")).in(aliases);
    }

    private static Specification<Internship> hasCompany(String company) {
        if (company == null || company.isBlank()) return null;
        return (root, query, cb) -> cb.like(
                cb.lower(root.join("company").get("name")),
                "%" + company.trim().toLowerCase() + "%"
        );
    }

    private static Specification<Internship> hasLocation(String location) {
        if (location == null || location.isBlank()) return null;
        return (root, query, cb) -> cb.like(cb.lower(root.get("location")), "%" + location.trim().toLowerCase() + "%");
    }

    private static Specification<Internship> hasRemote(RemoteType remote) {
        if (remote == null) return null;
        return (root, query, cb) -> cb.equal(root.get("remote"), remote);
    }

    private static Specification<Internship> hasType(InternshipType type) {
        if (type == null) return null;
        return (root, query, cb) -> cb.equal(root.get("internshipType"), type);
    }

    private static Specification<Internship> isPaidOnly(Boolean paidOnly) {
        if (!Boolean.TRUE.equals(paidOnly)) return null;
        return (root, query, cb) -> cb.isTrue(root.get("paid"));
    }

    private static Specification<Internship> hasMaxDuration(Integer maxWeeks) {
        if (maxWeeks == null || maxWeeks <= 0) return null;
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("durationWeeks"), maxWeeks);
    }

    public static List<String> sectorAliases(String sector) {
        String normalized = sector.trim().toLowerCase();
        return switch (normalized) {
            case "informatique / it", "it", "ict", "informatique", "software", "developpement", "développement" ->
                    List.of("informatique / it", "it", "ict", "informatique", "software", "developpement", "développement");
            case "comptabilite / finance", "comptabilité / finance", "finance", "comptabilite", "comptabilité", "comptable", "accounting" ->
                    List.of("comptabilite / finance", "comptabilité / finance", "finance", "comptabilite", "comptabilité", "comptable", "accounting");
            case "marketing / communication", "marketing", "communication" ->
                    List.of("marketing / communication", "marketing", "communication");
            case "vente / commerce", "vente", "commerce", "commercial" ->
                    List.of("vente / commerce", "vente", "commerce", "commercial");
            case "administration / secretariat", "administration / secrétariat", "administration", "secretariat", "secrétariat" ->
                    List.of("administration / secretariat", "administration / secrétariat", "administration", "secretariat", "secrétariat");
            case "logistique / supply chain", "logistique", "supply chain" ->
                    List.of("logistique / supply chain", "logistique", "supply chain");
            case "ingenierie / technique", "ingénierie / technique", "ingenierie", "ingénierie", "technique" ->
                    List.of("ingenierie / technique", "ingénierie / technique", "ingenierie", "ingénierie", "technique");
            default -> List.of(normalized);
        };
    }
}
