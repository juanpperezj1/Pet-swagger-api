package com.scotiabank.middleware.petcommand.dto.error;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        String code,
        String message,
        String path,
        int status,
        Instant timestamp,
        List<String> details
) {
}