package be.smc.education.mystage.api.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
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
    @PreAuthorize("hasRole('ETUDIANT')")
    public StudentResponse getMyProfile(@AuthenticationPrincipal User user) {
        return studentService.getMyProfile(user.getId());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('ETUDIANT')")
    public StudentResponse updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateStudentRequest request
    ) {
        return studentService.updateProfile(user.getId(), request);
    }

    @DeleteMapping("/me")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<Void> deleteAccount(@AuthenticationPrincipal User user) {
        studentService.deleteAccount(user.getId());
        return ResponseEntity.noContent().build();
    }
}
