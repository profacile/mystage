package be.smc.education.mystage.api.controller;

import be.smc.education.mystage.api.dto.request.JoinSchoolRequest;
import be.smc.education.mystage.api.dto.request.UpdateStudentRequest;
import be.smc.education.mystage.api.dto.response.StudentResponse;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.application.service.StudentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Students")
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentResponse getMyProfile(@AuthenticationPrincipal User user) {
        return studentService.getMyProfile(user.getId());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentResponse updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateStudentRequest request
    ) {
        return studentService.updateProfile(user.getId(), request);
    }

    @PostMapping("/me/school")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentResponse joinSchool(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody JoinSchoolRequest request
    ) {
        return studentService.joinSchool(user.getId(), request.joinCode());
    }

    @DeleteMapping("/me/school")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentResponse leaveSchool(@AuthenticationPrincipal User user) {
        return studentService.leaveSchool(user.getId());
    }

    @DeleteMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Void> deleteAccount(@AuthenticationPrincipal User user) {
        studentService.deleteAccount(user.getId());
        return ResponseEntity.noContent().build();
    }
}
