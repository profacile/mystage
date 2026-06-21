package be.smc.education.mystage.api.controller;

import be.smc.education.mystage.api.dto.response.InternshipResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.application.service.SavedInternshipService;
import be.smc.education.mystage.domain.entity.User;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/internships")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Saved Internships")
public class SavedInternshipController {

    private final SavedInternshipService savedInternshipService;

    @GetMapping("/saved")
    @PreAuthorize("hasRole('STUDENT')")
    public PageResponse<InternshipResponse> getSaved(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return savedInternshipService.getSaved(user.getId(), page, size);
    }

    @PostMapping("/{id}/save")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Void> save(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        savedInternshipService.save(user.getId(), id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/save")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Void> unsave(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        savedInternshipService.unsave(user.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/saved")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Boolean> isSaved(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(savedInternshipService.isSaved(user.getId(), id));
    }
}