package com.scotiabank.middleware.petcommand.infrastructure.client;

import com.scotiabank.middleware.petcommand.dto.request.AuditRequest;
import com.scotiabank.middleware.petcommand.util.TraceHeaders;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditClient {

    private final RestClient restClient;

    @Value("${services.audit-observability-service.base-url}")
    private String auditBaseUrl;

    public void sendAudit(AuditRequest request) {
        try {
            restClient.post()
                    .uri(auditBaseUrl + "/internal/audit")
                    .headers(TraceHeaders::addTraceHeaders)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception exception) {
            log.warn("Audit service unavailable. Audit event was not sent. reason={}", exception.getMessage());
        }
    }
}