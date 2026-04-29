package be.smc.education.mystage.api.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Companies")
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping("/{id}")
    public CompanyResponse getById(@PathVariable Long id) {
        return companyService.getById(id);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public CompanyResponse getMyProfile(@AuthenticationPrincipal User user) {
        return companyService.getMyProfile(user.getId());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public CompanyResponse updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateCompanyRequest request
    ) {
        return companyService.updateProfile(user.getId(), request);
    }

    @DeleteMapping("/me")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public ResponseEntity<Void> deleteAccount(@AuthenticationPrincipal User user) {
        companyService.deleteAccount(user.getId());
        return ResponseEntity.noContent().build();
    }
}
