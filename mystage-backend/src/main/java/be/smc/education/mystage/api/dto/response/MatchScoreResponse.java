package be.smc.education.mystage.api.dto.response;

import java.util.List;

/** targetId = id de l'offre (vue étudiant) ou de la candidature (vue entreprise). */
public record MatchScoreResponse(
        Long targetId,
        int score,
        List<String> matchedSkills,
        List<String> missingSkills,
        boolean profileIncomplete
) {
}
