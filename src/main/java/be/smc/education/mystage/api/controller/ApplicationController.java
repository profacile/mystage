package be.smc.education.mystage.api.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/internships/{internshipId}/apply")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ETUDIANT')")
    public ApplicationResponse apply(
            @AuthenticationPrincipal User user,
            @PathVariable Long internshipId,
            @RequestBody ApplyRequest request
    ) {
        return applicationService.apply(user.getId(), internshipId, request);
    }

    @GetMapping("/applications/mine")
    @PreAuthorize("hasRole('ETUDIANT')")
    public PageResponse<ApplicationResponse> getMyApplications(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return applicationService.getMyApplications(user.getId(), page, size);
    }

    @GetMapping("/internships/{internshipId}/applications")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public PageResponse<ApplicationResponse> getApplicationsForInternship(
            @AuthenticationPrincipal User user,
            @PathVariable Long internshipId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return applicationService.getApplicationsForInternship(user.getId(), internshipId, page, size);
    }

    @GetMapping("/applications/{id}")
    public ApplicationResponse getById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        return applicationService.getById(user.getId(), id);
    }

    @PatchMapping("/applications/{id}/status")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public ApplicationResponse updateStatus(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestParam ApplicationStatus status
    ) {
        return applicationService.updateStatus(user.getId(), id, status);
    }

    @DeleteMapping("/applications/{id}")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<Void> withdraw(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        applicationService.withdraw(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
