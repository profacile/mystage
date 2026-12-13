package be.smc.education.mystage.api.controller;

import be.smc.education.mystage.api.dto.request.UpdateSchoolRequest;
import be.smc.education.mystage.api.dto.response.SchoolApplicationDetailResponse;
import be.smc.education.mystage.api.dto.response.SchoolResponse;
import be.smc.education.mystage.api.dto.response.SchoolStudentResponse;
import be.smc.education.mystage.application.service.SchoolService;
import be.smc.education.mystage.domain.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/schools/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SCHOOL')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Schools")
public class SchoolController {

    private final SchoolService schoolService;

    @GetMapping
    @Operation(summary = "Profil de l'établissement connecté")
    public SchoolResponse getMyProfile(@AuthenticationPrincipal User user) {
        return schoolService.getMyProfile(user.getId());
    }

    @PutMapping
    @Operation(summary = "Mise à jour du profil de l'établissement")
    public SchoolResponse updateProfile(@AuthenticationPrincipal User user,
                                        @Valid @RequestBody UpdateSchoolRequest request) {
        return schoolService.updateProfile(user.getId(), request);
    }

    @PostMapping("/join-code")
    @Operation(summary = "Génère un nouveau code de rattachement")
    public SchoolResponse regenerateJoinCode(@AuthenticationPrincipal User user) {
        return schoolService.regenerateJoinCode(user.getId());
    }

    @GetMapping("/students")
    @Operation(summary = "Étudiants rattachés et suivi de leurs stages")
    public List<SchoolStudentResponse> getMyStudents(@AuthenticationPrincipal User user) {
        return schoolService.getMyStudents(user.getId());
    }

    @DeleteMapping("/students/{studentId}")
    @Operation(summary = "Retire un étudiant de l'établissement")
    public ResponseEntity<Void> removeStudent(@AuthenticationPrincipal User user, @PathVariable Long studentId) {
        schoolService.removeStudent(user.getId(), studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/applications/{applicationId}")
    @Operation(summary = "Détail d'un stage d'un étudiant rattaché")
    public SchoolApplicationDetailResponse getStudentApplication(@AuthenticationPrincipal User user,
                                                                 @PathVariable Long applicationId) {
        return schoolService.getStudentApplication(user.getId(), applicationId);
    }
}
