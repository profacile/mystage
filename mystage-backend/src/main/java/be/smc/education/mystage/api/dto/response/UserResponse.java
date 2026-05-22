package be.smc.education.mystage.api.dto.response;

import be.smc.education.mystage.domain.enums.Role;

public record UserResponse(Long id, String email, Role role, boolean enabled) {}