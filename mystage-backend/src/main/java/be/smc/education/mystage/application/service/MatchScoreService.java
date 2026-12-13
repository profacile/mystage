package be.smc.education.mystage.application.service;

import be.smc.education.mystage.api.dto.response.MatchScoreResponse;

import java.util.List;

public interface MatchScoreService {

    /** Scores de l'étudiant connecté pour une liste d'offres (au plus 50). */
    List<MatchScoreResponse> scoresForStudent(Long userId, List<Long> internshipIds);

    /** Scores des candidats d'une offre de l'entreprise connectée. */
    List<MatchScoreResponse> scoresForCompanyInternship(Long userId, Long internshipId);
}
