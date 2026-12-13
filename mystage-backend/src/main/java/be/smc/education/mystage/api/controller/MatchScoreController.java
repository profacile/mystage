package be.smc.education.mystage.api.controller;

import be.smc.education.mystage.api.dto.response.MatchScoreResponse;
import be.smc.education.mystage.application.service.MatchScoreService;
import be.smc.education.mystage.domain.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/match-scores")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Match scores")
public class MatchScoreController {

    private final MatchScoreService matchScoreService;

    @GetMapping("/internships")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Compatibilité de l'étudiant connecté avec des offres")
    public List<MatchScoreResponse> forStudent(@AuthenticationPrincipal User user, @RequestParam List<Long> ids) {
        return matchScoreService.scoresForStudent(user.getId(), ids);
    }

    @GetMapping("/internships/{internshipId}/applications")
    @PreAuthorize("hasRole('COMPANY')")
    @Operation(summary = "Compatibilité des candidats d'une offre")
    public List<MatchScoreResponse> forCompany(@AuthenticationPrincipal User user, @PathVariable Long internshipId) {
        return matchScoreService.scoresForCompanyInternship(user.getId(), internshipId);
    }
}
