package be.smc.education.mystage.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class AuthRateLimitFilterTest {

    private final AuthRateLimitFilter filter = new AuthRateLimitFilter(
            new ObjectMapper(), 2, 60, 2, 60, 2, 60
    );

    @Test
    void blocksSensitiveAuthEndpointAfterConfiguredLimit() throws Exception {
        MockHttpServletResponse first = executePost("/api/v1/auth/login", "203.0.113.10");
        MockHttpServletResponse second = executePost("/api/v1/auth/login", "203.0.113.10");
        MockHttpServletResponse blocked = executePost("/api/v1/auth/login", "203.0.113.10");

        assertThat(first.getStatus()).isEqualTo(200);
        assertThat(second.getStatus()).isEqualTo(200);
        assertThat(blocked.getStatus()).isEqualTo(429);
        assertThat(blocked.getHeader("Retry-After")).isNotBlank();
        assertThat(blocked.getCharacterEncoding()).isEqualTo("UTF-8");
        assertThat(blocked.getContentAsString()).contains("Trop de tentatives");
    }

    @Test
    void maintainsIndependentLimitsPerClientAndEndpoint() throws Exception {
        executePost("/api/v1/auth/login", "203.0.113.20");
        executePost("/api/v1/auth/login", "203.0.113.20");

        assertThat(executePost("/api/v1/auth/login", "203.0.113.21").getStatus()).isEqualTo(200);
        assertThat(executePost("/api/v1/auth/forgot-password", "203.0.113.20").getStatus()).isEqualTo(200);
    }

    @Test
    void ignoresNonSensitiveRequests() throws Exception {
        assertThat(executePost("/api/v1/internships", "203.0.113.30").getStatus()).isEqualTo(200);
    }

    private MockHttpServletResponse executePost(String uri, String forwardedFor) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", uri);
        request.setRemoteAddr(forwardedFor);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }
}
