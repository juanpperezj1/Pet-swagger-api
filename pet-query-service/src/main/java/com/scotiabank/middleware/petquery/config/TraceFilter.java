package com.scotiabank.middleware.petquery.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TraceFilter extends OncePerRequestFilter {

    private static final String REQUEST_ID = "requestId";
    private static final String TRANSACTION_ID = "transactionId";
    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(TraceFilter.class);
    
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

            MDC.clear();
        }
    }

    private String getOrGenerate(String value) {
        return value == null || value.isBlank()
                ? UUID.randomUUID().toString()
                : value;
    }
}