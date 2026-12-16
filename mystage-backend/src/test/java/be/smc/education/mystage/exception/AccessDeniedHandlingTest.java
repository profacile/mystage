package be.smc.education.mystage.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GlobalExceptionHandler — accès refusé")
class AccessDeniedHandlingTest {

    @RestController
    static class ProbeController {
        @GetMapping("/probe/denied")
        void denied() {
            throw new AccessDeniedException("nope");
        }

        @GetMapping("/probe/pre-authorize")
        void preAuthorize() {
            // Exception levée par @PreAuthorize depuis Spring Security 6.3
            throw new AuthorizationDeniedException("Access Denied", new AuthorizationDecision(false));
        }

        @GetMapping("/probe/boom")
        void boom() {
            throw new RuntimeException("boom");
        }
    }

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ProbeController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    @DisplayName("AccessDeniedException → 403")
    void accessDeniedReturns403() throws Exception {
        mockMvc.perform(get("/probe/denied"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Accès refusé"));
    }

    @Test
    @DisplayName("Refus @PreAuthorize → 403")
    void preAuthorizeDeniedReturns403() throws Exception {
        mockMvc.perform(get("/probe/pre-authorize"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Autre exception → toujours 500")
    void otherExceptionsStill500() throws Exception {
        mockMvc.perform(get("/probe/boom"))
                .andExpect(status().isInternalServerError());
    }
}
