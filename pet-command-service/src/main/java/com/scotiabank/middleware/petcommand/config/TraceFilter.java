package com.scotiabank.middleware.petcommand.config;

import com.scotiabank.middleware.petcommand.dto.request.AuditRequest;
import com.scotiabank.middleware.petcommand.infrastructure.client.AuditClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TraceFilter extends OncePerRequestFilter {

    private static final org.slf4j.Logger logger =
            org.slf4j.LoggerFactory.getLogger(TraceFilter.class);

    private static final String REQUEST_ID = "requestId";
    private static final String TRANSACTION_ID = "transactionId";

    private final AuditClient auditClient;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String requestId = getOrGenerate(request.getHeader("X-Request-Id"));
        String transactionId = getOrGenerate(request.getHeader("X-Transaction-Id"));

        MDC.put(REQUEST_ID, requestId);
        MDC.put(TRANSACTION_ID, transactionId);

        response.setHeader("X-Request-Id", requestId);
        response.setHeader("X-Transaction-Id", transactionId);

        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(request, response);
        } finally {
            long elapsedTime = System.currentTimeMillis() - startTime;

            logger.info(
                    "Request completed. method={}, uri={}, status={}, elapsedTimeMs={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    elapsedTime
            );

            sendAuditEvent(request, response, elapsedTime);

            MDC.clear();
        }
    }

    private void sendAuditEvent(
            HttpServletRequest request,
            HttpServletResponse response,
            long elapsedTime
    ) {
        if (request.getRequestURI().startsWith("/actuator")
                || request.getRequestURI().startsWith("/swagger-ui")
                || request.getRequestURI().startsWith("/v3/api-docs")) {
            return;
        }

        AuditRequest auditRequest = new AuditRequest(
                MDC.get(REQUEST_ID),
                MDC.get(TRANSACTION_ID),
                "pet-command-service",
                resolveOperation(request),
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                elapsedTime,
                Instant.now()
        );

        auditClient.sendAudit(auditRequest);
    }

    private String resolveOperation(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        if ("GET".equals(method) && uri.startsWith("/internal/pets/")) {
            return "GET_PET_BY_ID";
        }

        if ("POST".equals(method) && "/api/pet".equals(uri)) {
            return "CREATE_PET_TRANSACTION";
        }

        return "UNKNOWN_OPERATION";
    }

    private String getOrGenerate(String value) {
        return value == null || value.isBlank()
                ? UUID.randomUUID().toString()
                : value;
    }
}