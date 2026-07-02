package com.scotiabank.middleware.petcommand.util;

import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;

public final class TraceHeaders {

    public static final String REQUEST_ID = "X-Request-Id";
    public static final String TRANSACTION_ID = "X-Transaction-Id";

    private TraceHeaders() {
    }

    public static void addTraceHeaders(HttpHeaders headers) {
        String requestId = MDC.get("requestId");
        String transactionId = MDC.get("transactionId");

        if (requestId != null) {
            headers.add(REQUEST_ID, requestId);
        }

        if (transactionId != null) {
            headers.add(TRANSACTION_ID, transactionId);
        }
    }
}