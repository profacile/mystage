package be.smc.education.mystage.application.service.impl;

import be.smc.education.mystage.api.dto.request.CreateInternshipRequest;
import be.smc.education.mystage.api.dto.request.InternshipSearchRequest;
import be.smc.education.mystage.api.dto.request.UpdateInternshipRequest;
import be.smc.education.mystage.api.dto.response.InternshipResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.api.mapper.InternshipMapper;
import be.smc.education.mystage.application.service.InternshipService;
import be.smc.education.mystage.domain.entity.Company;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.enums.InternshipStatus;
import be.smc.education.mystage.domain.enums.RemoteType;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.CompanyRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InternshipServiceImpl implements InternshipService {

    private final InternshipRepository internshipRepository;
    private final CompanyRepository companyRepository;
    private final InternshipMapper internshipMapper;

    @Override
    public PageResponse<InternshipResponse> search(InternshipSearchRequest filters, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        // Specification.where() déprécié → on part directement de hasStatus (toujours non-null)
        Specification<Internship> spec = hasStatus(InternshipStatus.PUBLISHED)
                .and(hasKeyword(filters.keyword()))
                .and(hasCompany(filters.company()))
                .and(hasSector(filters.sector()))
                .and(hasLocation(filters.location()))
                .and(hasRemote(filters.remote()));

        return PageResponse.from(
                internshipRepository.findAll(spec, pageable)
                        .map(internshipMapper::toResponse)
        );
    }

    @Override
    public InternshipResponse getById(Long id, Long userId) {
        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stage non trouvé avec l'ID: " + id));

        if (internship.getStatus() != InternshipStatus.PUBLISHED
                && !isOwnedByCompanyUser(internship, userId)) {
            throw new ResourceNotFoundException("Stage non trouvé avec l'ID: " + id);
        }

        return internshipMapper.toResponse(internship);
    }

    @Override
    public PageResponse<InternshipResponse> getMyInternships(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Entreprise non trouvée pour l'utilisateur: " + userId));

        return PageResponse.from(
                internshipRepository.findByCompanyId(company.getId(), pageable)
                        .map(internshipMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public InternshipResponse create(Long userId, CreateInternshipRequest request) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Entreprise non trouvée pour l'utilisateur: " + userId));

        Internship internship = internshipMapper.toEntity(request);
        internship.setCompany(company);

        return internshipMapper.toResponse(internshipRepository.save(internship));
    }

    @Override
    @Transactional
    public InternshipResponse update(Long userId, Long internshipId, UpdateInternshipRequest request) {
        Internship internship = getOwnedInternship(userId, internshipId);
        internshipMapper.updateEntityFromRequest(request, internship);
        return internshipMapper.toResponse(internshipRepository.save(internship));
    }

    @Override
    @Transactional
    public InternshipResponse publish(Long userId, Long internshipId) {
        Internship internship = getOwnedInternship(userId, internshipId);

        if (internship.getStatus() != InternshipStatus.DRAFT) {
            throw new IllegalStateException("Seul un stage en DRAFT peut être publié");
        }

        internship.setStatus(InternshipStatus.PUBLISHED);
        return internshipMapper.toResponse(internshipRepository.save(internship));
    }

    @Override
    @Transactional
    public InternshipResponse close(Long userId, Long internshipId) {
        Internship internship = getOwnedInternship(userId, internshipId);

        if (internship.getStatus() != InternshipStatus.PUBLISHED) {
            throw new IllegalStateException("Seul un stage PUBLISHED peut être clôturé");
        }

        internship.setStatus(InternshipStatus.CLOSED);
        return internshipMapper.toResponse(internshipRepository.save(internship));
    }

    @Override
    @Transactional
    public void delete(Long userId, Long internshipId) {
        Internship internship = getOwnedInternship(userId, internshipId);

        if (internship.getStatus() != InternshipStatus.DRAFT) {
            throw new IllegalStateException("Seul un stage en DRAFT peut être supprimé");
        }

        internshipRepository.delete(internship);
    }

    // ── Helper ───────────────────────────────

    private Internship getOwnedInternship(Long userId, Long internshipId) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Entreprise non trouvée pour l'utilisateur: " + userId));

        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stage non trouvé avec l'ID: " + internshipId));

        if (!internship.getCompany().getId().equals(company.getId())) {
            throw new IllegalStateException("Ce stage n'appartient pas à votre entreprise");
        }

        return internship;
    }

    private boolean isOwnedByCompanyUser(Internship internship, Long userId) {
        return userId != null
                && internship.getCompany().getUser().getId().equals(userId);
    }

    // ── Specifications ───────────────────────

    private Specification<Internship> hasStatus(InternshipStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private Specification<Internship> hasKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return null;
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), "%" + keyword.toLowerCase() + "%"),
                cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%")
        );
    }

    private Specification<Internship> hasSector(String sector) {
        if (sector == null || sector.isBlank()) return null;
        List<String> aliases = sectorAliases(sector);
        return (root, query, cb) -> cb.lower(root.get("sector")).in(aliases);
    }

    private Specification<Internship> hasCompany(String company) {
        if (company == null || company.isBlank()) return null;
        return (root, query, cb) -> cb.like(
                cb.lower(root.join("company").get("name")),
                "%" + company.toLowerCase() + "%"
        );
    }

    private Specification<Internship> hasLocation(String location) {
        if (location == null || location.isBlank()) return null;
        return (root, query, cb) -> cb.like(cb.lower(root.get("location")), "%" + location.toLowerCase() + "%");
    }

    private Specification<Internship> hasRemote(RemoteType remote) {
        if (remote == null) return null;
        return (root, query, cb) -> cb.equal(root.get("remote"), remote);
    }

    private List<String> sectorAliases(String sector) {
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
