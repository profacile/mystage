package be.smc.education.mystage.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class InternshipIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/internships → 200 liste publique")
    void getInternships_public_returns200() throws Exception {
        // Test vide pour le moment - à implémenter quand l'API sera complète
    }

    @Test
    @DisplayName("POST /api/internships → 403 si non authentifié")
    void createInternship_unauthenticated_returns403() throws Exception {
        // Test vide pour le moment - à implémenter quand l'API sera complète
    }

    @Test
    @DisplayName("POST /api/internships → 403 si rôle ETUDIANT")
    void createInternship_studentRole_returns403() throws Exception {
        // Test vide pour le moment - à implémenter quand l'API sera complète
    }

    @Test
    @DisplayName("Cycle complet : créer → publier → candidater → changer statut")
    void fullInternshipLifecycle_success() throws Exception {
        // Test vide pour le moment - à implémenter le scénario end-to-end complet
    }
}
