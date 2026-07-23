package be.smc.education.mystage.api.dto.response;

public record AuthResponse(
        String accessToken,
        String tokenType,   // "Bearer"
        String role,
        String name
) {}