package be.smc.education.mystage.application.service;

import be.smc.education.mystage.api.dto.request.UpdateSchoolRequest;
import be.smc.education.mystage.api.dto.response.SchoolApplicationDetailResponse;
import be.smc.education.mystage.api.dto.response.SchoolResponse;
import be.smc.education.mystage.api.dto.response.SchoolStudentResponse;

import java.util.List;

public interface SchoolService {

    SchoolResponse getMyProfile(Long userId);

    SchoolResponse updateProfile(Long userId, UpdateSchoolRequest request);

    /** Génère un nouveau code : l'ancien ne permet plus de se rattacher. */
    SchoolResponse regenerateJoinCode(Long userId);

    /** Étudiants rattachés et l'état de leurs candidatures / stages. */
    List<SchoolStudentResponse> getMyStudents(Long userId);

    /** Détail d'une candidature d'un étudiant rattaché (convention, tâches). */
    SchoolApplicationDetailResponse getStudentApplication(Long userId, Long applicationId);

    /** Retire un étudiant de l'établissement. */
    void removeStudent(Long userId, Long studentId);

    String generateUniqueJoinCode();
}
