package be.smc.education.mystage.api.controller;

import be.smc.education.mystage.api.dto.request.CreateJobAlertRequest;
import be.smc.education.mystage.api.dto.response.JobAlertResponse;
import be.smc.education.mystage.application.service.JobAlertService;
import be.smc.education.mystage.domain.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students/me/alerts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Job alerts")
public class JobAlertController {

    private final JobAlertService jobAlertService;

    @GetMapping
    @Operation(summary = "Mes alertes e-mail")
    public List<JobAlertResponse> getMyAlerts(@AuthenticationPrincipal User user) {
        return jobAlertService.getMyAlerts(user.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crée une alerte à partir d'une recherche")
    public JobAlertResponse create(@AuthenticationPrincipal User user,
                                   @Valid @RequestBody CreateJobAlertRequest request) {
        return jobAlertService.create(user.getId(), request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime une alerte")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user, @PathVariable Long id) {
        jobAlertService.delete(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
