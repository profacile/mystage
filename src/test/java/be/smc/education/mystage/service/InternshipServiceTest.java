package be.smc.education.mystage.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InternshipServiceTest {

    // TODO: @Mock InternshipRepository, CompanyRepository
    @InjectMocks
    InternshipServiceImpl internshipService;

    @Test
    @DisplayName("publish : statut DRAFT → devient PUBLISHED")
    void publish_draftInternship_becomesPublished() {
        // TODO
    }

    @Test
    @DisplayName("publish : statut PUBLISHED → lève IllegalStateException")
    void publish_alreadyPublished_throwsIllegalState() {
        // TODO
    }

    @Test
    @DisplayName("delete : statut PUBLISHED → lève IllegalStateException")
    void delete_publishedInternship_throwsIllegalState() {
        // TODO
    }

    @Test
    @DisplayName("update : entreprise différente → lève AccessDeniedException")
    void update_wrongCompany_throwsAccessDenied() {
        // TODO
    }
}
