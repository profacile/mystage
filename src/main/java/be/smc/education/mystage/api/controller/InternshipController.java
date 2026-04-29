package be.smc.education.mystage.api.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/internships")
@RequiredArgsConstructor
@Tag(name = "Internships")
public class InternshipController {

    private final InternshipService internshipService;

    // ── Public ──────────────────────────────

    @GetMapping
    public PageResponse<InternshipResponse> search(
            InternshipSearchRequest filters,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return internshipService.search(filters, page, size);
    }

    @GetMapping("/{id}")
    public InternshipResponse getById(@PathVariable Long id) {
        return internshipService.getById(id);
    }

    // ── Company only ─────────────────────────

    @GetMapping("/mine")
    @PreAuthorize("hasRole('ENTREPRISE')")
    @SecurityRequirement(name = "bearerAuth")
    public PageResponse<InternshipResponse> getMyInternships(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return internshipService.getMyInternships(user.getId(), page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ENTREPRISE')")
    @SecurityRequirement(name = "bearerAuth")
    public InternshipResponse create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateInternshipRequest request
    ) {
        return internshipService.create(user.getId(), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ENTREPRISE')")
    @SecurityRequirement(name = "bearerAuth")
    public InternshipResponse update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody UpdateInternshipRequest request
    ) {
        return internshipService.update(user.getId(), id, request);
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasRole('ENTREPRISE')")
    @SecurityRequirement(name = "bearerAuth")
    public InternshipResponse publish(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return internshipService.publish(user.getId(), id);
    }

    @PatchMapping("/{id}/close")
    @PreAuthorize("hasRole('ENTREPRISE')")
    @SecurityRequirement(name = "bearerAuth")
    public InternshipResponse close(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return internshipService.close(user.getId(), id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ENTREPRISE')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user, @PathVariable Long id) {
        internshipService.delete(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
