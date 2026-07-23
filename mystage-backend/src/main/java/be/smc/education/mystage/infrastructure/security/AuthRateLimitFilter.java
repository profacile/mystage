package be.smc.education.mystage.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final String AUTH_PREFIX = "/api/v1/auth/";

    private final ObjectMapper objectMapper;
    private final Map<String, Limit> limits;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public AuthRateLimitFilter(
            ObjectMapper objectMapper,
            @Value("${app.rate-limit.login.max-attempts:10}") int loginMaxAttempts,
            @Value("${app.rate-limit.login.window-seconds:60}") long loginWindowSeconds,
            @Value("${app.rate-limit.registration.max-attempts:5}") int registrationMaxAttempts,
            @Value("${app.rate-limit.registration.window-seconds:3600}") long registrationWindowSeconds,
            @Value("${app.rate-limit.password-reset.max-attempts:3}") int passwordResetMaxAttempts,
            @Value("${app.rate-limit.password-reset.window-seconds:3600}") long passwordResetWindowSeconds
    ) {
        this.objectMapper = objectMapper;
        this.limits = Map.of(
                "login", new Limit(loginMaxAttempts, loginWindowSeconds),
                "register/student", new Limit(registrationMaxAttempts, registrationWindowSeconds),
                "register/company", new Limit(registrationMaxAttempts, registrationWindowSeconds),
                "register/admin", new Limit(registrationMaxAttempts, registrationWindowSeconds),
                "forgot-password", new Limit(passwordResetMaxAttempts, passwordResetWindowSeconds),
                "reset-password", new Limit(passwordResetMaxAttempts, passwordResetWindowSeconds)
        );
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod()) || limitKey(request) == null;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String endpoint = limitKey(request);
        Limit limit = limits.get(endpoint);
        long now = Instant.now().getEpochSecond();
        String clientKey = clientIp(request) + ":" + endpoint;

        Window window = windows.compute(clientKey, (key, current) -> {
            if (current == null || current.expiresAt <= now) {
                return new Window(new AtomicInteger(1), now + limit.windowSeconds);
            }
            current.attempts.incrementAndGet();
            return current;
        });

        if (window.attempts.get() > limit.maxAttempts) {
            long retryAfter = Math.max(1, window.expiresAt - now);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", Long.toString(retryAfter));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            objectMapper.writeValue(response.getWriter(), Map.of(
                    "status", HttpStatus.TOO_MANY_REQUESTS.value(),
                    "error", "Too Many Requests",
                    "message", "Trop de tentatives. Veuillez réessayer plus tard."
            ));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String limitKey(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (!path.startsWith(AUTH_PREFIX)) {
            return null;
        }
        String endpoint = path.substring(AUTH_PREFIX.length());
        return limits.containsKey(endpoint) ? endpoint : null;
    }

    private String clientIp(HttpServletRequest request) {
        return request.getRemoteAddr();
    }

    private record Limit(int maxAttempts, long windowSeconds) {}

    private record Window(AtomicInteger attempts, long expiresAt) {}
}
