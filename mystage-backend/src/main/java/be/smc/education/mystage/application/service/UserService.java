package be.smc.education.mystage.application.service;

import be.smc.education.mystage.api.dto.request.UpdateUserRequest;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.api.dto.response.UserResponse;

public interface UserService {

    /** Liste paginée de tous les utilisateurs (ADMIN) */
    PageResponse<UserResponse> findAll(int page, int size);

    /** Récupère un utilisateur par son ID */
    UserResponse findById(Long id);

    /** Récupère un utilisateur par son email */
    UserResponse findByEmail(String email);

    /** Vérifie si un email est déjà utilisé */
    boolean existsByEmail(String email);

    /** Modifie le rôle et/ou le statut d'un utilisateur (ADMIN) */
    UserResponse update(Long id, UpdateUserRequest request);

    /** Supprime un utilisateur (ADMIN) */
    void delete(Long id);
}