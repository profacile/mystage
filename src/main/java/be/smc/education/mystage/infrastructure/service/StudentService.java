package be.smc.education.mystage.infrastructure.service;

import be.smc.education.mystage.api.dto.request.UpdateStudentRequest;
import be.smc.education.mystage.api.dto.response.StudentResponse;

public interface StudentService {

    /** Récupère le profil d'un étudiant par son ID */
    StudentResponse getById(Long id);

    /** Récupère le profil de l'étudiant connecté */
    StudentResponse getMyProfile(Long userId);

    /** Met à jour le profil de l'étudiant connecté */
    StudentResponse updateProfile(Long userId, UpdateStudentRequest request);

    /** Supprime le compte étudiant */
    void deleteAccount(Long userId);
}