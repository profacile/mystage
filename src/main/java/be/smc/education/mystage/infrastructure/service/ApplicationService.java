package be.smc.education.mystage.infrastructure.service;

import be.smc.education.mystage.api.dto.request.ApplyRequest;
import be.smc.education.mystage.api.dto.response.ApplicationResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.domain.enums.ApplicationStatus;

public interface ApplicationService {

    /** Étudiant postule à un stage */
    ApplicationResponse apply(Long userId, Long internshipId, ApplyRequest request);

    /** Toutes les candidatures de l'étudiant connecté */
    PageResponse<ApplicationResponse> getMyApplications(Long userId, int page, int size);

    /** Toutes les candidatures reçues pour une offre (COMPANY only) */
    PageResponse<ApplicationResponse> getApplicationsForInternship(Long userId, Long internshipId, int page, int size);

    /** Détail d'une candidature */
    ApplicationResponse getById(Long userId, Long applicationId);

    /** Changer le statut d'une candidature (COMPANY only) */
    ApplicationResponse updateStatus(Long userId, Long applicationId, ApplicationStatus newStatus);

    /** Retirer sa candidature (STUDENT only, seulement si PENDING) */
    void withdraw(Long userId, Long applicationId);
}