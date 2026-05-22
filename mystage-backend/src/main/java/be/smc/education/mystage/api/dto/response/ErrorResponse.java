package be.smc.education.mystage.api.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(String message, int status, LocalDateTime timestamp, List<String> errors) {}