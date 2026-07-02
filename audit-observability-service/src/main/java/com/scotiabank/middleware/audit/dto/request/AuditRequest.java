package com.scotiabank.middleware.audit.dto.request;

import java.time.Instant;

public record AuditRequest(
        String requestId,
        String transactionId,
        String serviceName,
        String operation,
        String method,
        String uri,
        Integer statusCode,
        Long elapsedTimeMs,
        Instant timestamp
) {
}