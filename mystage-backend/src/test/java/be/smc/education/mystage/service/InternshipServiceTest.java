package be.smc.education.mystage.service;

import be.smc.education.mystage.api.dto.response.InternshipResponse;
import be.smc.education.mystage.api.mapper.InternshipMapper;
import be.smc.education.mystage.domain.entity.Company;
import be.smc.education.mystage.domain.entity.Internship;
import be.smc.education.mystage.domain.entity.User;
import be.smc.education.mystage.domain.enums.InternshipStatus;
import be.smc.education.mystage.domain.enums.RemoteType;
import be.smc.education.mystage.domain.enums.Role;
import be.smc.education.mystage.exception.ResourceNotFoundException;
import be.smc.education.mystage.infrastructure.persistence.CompanyRepository;
import be.smc.education.mystage.infrastructure.persistence.InternshipRepository;
import be.smc.education.mystage.application.service.impl.InternshipServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InternshipServiceTest {

    @Mock InternshipRepository internshipRepository;
    @Mock CompanyRepository companyRepository;
    @Mock InternshipMapper internshipMapper;
    @InjectMocks InternshipServiceImpl internshipService;

    @Test
    @DisplayName("publish : DRAFT → PUBLISHED")
    void publish_draftInternship_returnsPublished() {
        Company company = buildCompany(1L, 1L);
        Internship internship = buildInternship(1L, company, InternshipStatus.DRAFT);
        InternshipResponse response = buildResponse(1L, InternshipStatus.PUBLISHED);

        when(companyRepository.findByUserId(1L)).thenReturn(Optional.of(company));
        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));
        when(internshipRepository.save(internship)).thenReturn(internship);
        when(internshipMapper.toResponse(internship)).thenReturn(response);

        InternshipResponse result = internshipService.publish(1L, 1L);

        assertThat(result).isNotNull();
        assertThat(internship.getStatus()).isEqualTo(InternshipStatus.PUBLISHED);
    }

    @Test
    @DisplayName("publish : déjà PUBLISHED → exception")
    void publish_alreadyPublished_throwsException() {
        Company company = buildCompany(1L, 1L);
        Internship internship = buildInternship(1L, company, InternshipStatus.PUBLISHED);

        when(companyRepository.findByUserId(1L)).thenReturn(Optional.of(company));
        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

        assertThatThrownBy(() -> internshipService.publish(1L, 1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("delete : DRAFT → supprimé")
    void delete_draftInternship_deletesIt() {
        Company company = buildCompany(1L, 1L);
        Internship internship = buildInternship(1L, company, InternshipStatus.DRAFT);

        when(companyRepository.findByUserId(1L)).thenReturn(Optional.of(company));
        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

        internshipService.delete(1L, 1L);

        verify(internshipRepository).delete(internship);
    }

    @Test
    @DisplayName("delete : PUBLISHED → exception")
    void delete_publishedInternship_throwsException() {
        Company company = buildCompany(1L, 1L);
        Internship internship = buildInternship(1L, company, InternshipStatus.PUBLISHED);

        when(companyRepository.findByUserId(1L)).thenReturn(Optional.of(company));
        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

        assertThatThrownBy(() -> internshipService.delete(1L, 1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("getById : non trouvé → exception")
    void getById_notFound_throwsException() {
        when(internshipRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> internshipService.getById(99L, null))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getById_publishedInternship_isPublic() {
        Internship internship = buildInternship(
                1L, buildCompany(1L, 10L), InternshipStatus.PUBLISHED);
        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

        internshipService.getById(1L, null);

        verify(internshipMapper).toResponse(internship);
    }

    @Test
    void getById_draftInternship_isHiddenFromPublic() {
        Internship internship = buildInternship(
                1L, buildCompany(1L, 10L), InternshipStatus.DRAFT);
        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

        assertThatThrownBy(() -> internshipService.getById(1L, null))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(internshipMapper, never()).toResponse(internship);
    }

    @Test
    void getById_closedInternship_isHiddenFromAnotherCompany() {
        Internship internship = buildInternship(
                1L, buildCompany(1L, 10L), InternshipStatus.CLOSED);
        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

        assertThatThrownBy(() -> internshipService.getById(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getById_nonPublishedInternship_isVisibleToOwner() {
        Internship internship = buildInternship(
                1L, buildCompany(1L, 10L), InternshipStatus.DRAFT);
        when(internshipRepository.findById(1L)).thenReturn(Optional.of(internship));

        internshipService.getById(1L, 10L);

        verify(internshipMapper).toResponse(internship);
    }

    // ── Helpers ─────────────────────────────

    private Company buildCompany(Long companyId, Long userId) {
        User user = User.builder()
                .email("company@test.com")
                .password("hash")
                .role(Role.COMPANY)
                .build();
        user.setId(userId);

        Company company = Company.builder()
                .user(user)
                .name("Test Co")
                .build();
        company.setId(companyId);

        return company;
    }

    private Internship buildInternship(Long id, Company company, InternshipStatus status) {
        Internship internship = Internship.builder()
                .title("Stage Dev")
                .description("Description")
                .remote(RemoteType.HYBRID)
                .company(company)
                .status(status)
                .build();
        internship.setId(id);
        return internship;
    }

    private InternshipResponse buildResponse(Long id, InternshipStatus status) {
        return new InternshipResponse(id, "Stage Dev", "Description", null,
                RemoteType.HYBRID, null, null, null, null, 1L, "Test Co", null, status, null, false, null);
    }
}
