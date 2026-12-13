package be.smc.education.mystage.application.service;

import be.smc.education.mystage.api.dto.request.UpdateStudentRequest;
import be.smc.education.mystage.api.dto.response.StudentResponse;

public interface StudentService {

    /** Récupère le profil d'un étudiant par son ID */
    StudentResponse getById(Long id);

    /** Récupère le profil de l'étudiant connecté */
    StudentResponse getMyProfile(Long userId);

    /** Met à jour le profil de l'étudiant connecté */
    StudentResponse updateProfile(Long userId, UpdateStudentRequest request);

    /** Rattache l'étudiant à un établissement avec le code école */
    StudentResponse joinSchool(Long userId, String joinCode);

    /** Retire le rattachement à l'établissement */
    StudentResponse leaveSchool(Long userId);

    /** Supprime le compte étudiant */
    void deleteAccount(Long userId);
}