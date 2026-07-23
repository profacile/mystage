package be.smc.education.mystage.api.controller;

import be.smc.education.mystage.api.dto.request.CreateInternshipTaskRequest;
import be.smc.education.mystage.api.dto.request.ReviewInternshipTaskRequest;
import be.smc.education.mystage.api.dto.request.SubmitInternshipTaskRequest;
import be.smc.education.mystage.api.dto.response.InternshipTaskResponse;
import be.smc.education.mystage.application.service.InternshipTaskService;
import be.smc.education.mystage.domain.entity.User;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Internship follow-up")
public class InternshipTaskController {

    private final InternshipTaskService taskService;

    @GetMapping("/applications/{applicationId}/tasks")
    @PreAuthorize("hasAnyRole('STUDENT', 'COMPANY', 'ADMIN')")
    public List<InternshipTaskResponse> getTasks(
            @AuthenticationPrincipal User user,
            @PathVariable Long applicationId
    ) {
        return taskService.getTasks(user.getId(), applicationId);
    }

    @PostMapping("/applications/{applicationId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('COMPANY')")
    public InternshipTaskResponse createTask(
            @AuthenticationPrincipal User user,
            @PathVariable Long applicationId,
            @RequestBody CreateInternshipTaskRequest request
    ) {
        return taskService.createTask(user.getId(), applicationId, request);
    }

    @PatchMapping("/tasks/{taskId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public InternshipTaskResponse submitTask(
            @AuthenticationPrincipal User user,
            @PathVariable Long taskId,
            @RequestBody SubmitInternshipTaskRequest request
    ) {
        return taskService.submitTask(user.getId(), taskId, request);
    }

    @PatchMapping("/tasks/{taskId}/review")
    @PreAuthorize("hasRole('COMPANY')")
    public InternshipTaskResponse reviewTask(
            @AuthenticationPrincipal User user,
            @PathVariable Long taskId,
            @RequestBody ReviewInternshipTaskRequest request
    ) {
        return taskService.reviewTask(user.getId(), taskId, request);
    }

    @DeleteMapping("/tasks/{taskId}")
    @PreAuthorize("hasRole('COMPANY')")
    public void deleteTask(
            @AuthenticationPrincipal User user,
            @PathVariable Long taskId
    ) {
        taskService.deleteTask(user.getId(), taskId);
    }
}
