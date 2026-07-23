package be.smc.education.mystage.api.dto.request;

import be.smc.education.mystage.domain.enums.ApplicationAdminStatus;

public record UpdateApplicationAdminRequest(
        ApplicationAdminStatus adminStatus,
        String adminNotes
) {}
