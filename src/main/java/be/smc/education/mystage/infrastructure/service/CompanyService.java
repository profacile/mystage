package be.smc.education.mystage.infrastructure.service;

import be.smc.education.mystage.api.dto.request.UpdateCompanyRequest;
import be.smc.education.mystage.api.dto.response.CompanyResponse;

public interface CompanyService {

    /** Récupère le profil public d'une entreprise */
    CompanyResponse getById(Long id);

    /** Récupère le profil de l'entreprise connectée */
    CompanyResponse getMyProfile(Long userId);

    /** Met à jour le profil de l'entreprise connectée */
    CompanyResponse updateProfile(Long userId, UpdateCompanyRequest request);

    /** Supprime le compte entreprise */
    void deleteAccount(Long userId);
}