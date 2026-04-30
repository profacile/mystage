package be.smc.education.mystage.api.controller;

import be.smc.education.mystage.api.dto.request.CreateInternshipRequest;
import be.smc.education.mystage.api.dto.request.InternshipSearchRequest;
import be.smc.education.mystage.api.dto.request.UpdateInternshipRequest;
import be.smc.education.mystage.api.dto.response.InternshipResponse;
import be.smc.education.mystage.api.dto.response.PageResponse;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.infrastructure.service.InternshipService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    @PreAuthorize("hasRole('COMPANY')")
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
    @PreAuthorize("hasRole('COMPANY')")
    @SecurityRequirement(name = "bearerAuth")
    public InternshipResponse create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateInternshipRequest request
    ) {
        return internshipService.create(user.getId(), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    @SecurityRequirement(name = "bearerAuth")
    public InternshipResponse update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody UpdateInternshipRequest request
    ) {
        return internshipService.update(user.getId(), id, request);
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasRole('COMPANY')")
    @SecurityRequirement(name = "bearerAuth")
    public InternshipResponse publish(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return internshipService.publish(user.getId(), id);
    }

    @PatchMapping("/{id}/close")
    @PreAuthorize("hasRole('COMPANY')")
    @SecurityRequirement(name = "bearerAuth")
    public InternshipResponse close(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return internshipService.close(user.getId(), id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user, @PathVariable Long id) {
        internshipService.delete(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
