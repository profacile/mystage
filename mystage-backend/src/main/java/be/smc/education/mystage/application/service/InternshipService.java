package be.smc.education.mystage.application.service;

import be.smc.education.mystage.api.dto.request.CreateInternshipRequest;
import be.smc.education.mystage.api.dto.request.InternshipSearchRequest;
import be.smc.education.mystage.api.dto.request.UpdateInternshipRequest;
import be.smc.education.mystage.api.dto.response.InternshipResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;

public interface InternshipService {

    /** Recherche paginée + filtres (secteur, remote, localisation, mot-clé) */
    PageResponse<InternshipResponse> search(InternshipSearchRequest filters, int page, int size);

    /** Détail d'une offre de stage */
    InternshipResponse getById(Long id, Long userId);

    /** Toutes les offres de l'entreprise connectée */
    PageResponse<InternshipResponse> getMyInternships(Long userId, int page, int size);

    /** Créer une offre (COMPANY only) */
    InternshipResponse create(Long userId, CreateInternshipRequest request);

    /** Modifier une offre (COMPANY only, doit être la sienne) */
    InternshipResponse update(Long userId, Long internshipId, UpdateInternshipRequest request);

    /** Publier une offre DRAFT → PUBLISHED */
    InternshipResponse publish(Long userId, Long internshipId);

    /** Clôturer une offre PUBLISHED → CLOSED */
    InternshipResponse close(Long userId, Long internshipId);

    /** Supprimer une offre (seulement si DRAFT) */
    void delete(Long userId, Long internshipId);
}
