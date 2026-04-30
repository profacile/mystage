package be.smc.education.mystage.api.controller;

import be.smc.education.mystage.api.dto.request.UpdateCompanyRequest;
import be.smc.education.mystage.api.dto.response.CompanyResponse;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.infrastructure.service.CompanyService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    @PreAuthorize("hasRole('COMPANY')")
    public CompanyResponse getMyProfile(@AuthenticationPrincipal User user) {
        return companyService.getMyProfile(user.getId());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('COMPANY')")
    public CompanyResponse updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateCompanyRequest request
    ) {
        return companyService.updateProfile(user.getId(), request);
    }

    @DeleteMapping("/me")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<Void> deleteAccount(@AuthenticationPrincipal User user) {
        companyService.deleteAccount(user.getId());
        return ResponseEntity.noContent().build();
    }
}
