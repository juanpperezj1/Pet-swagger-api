package com.scotiabank.middleware.audit.controller;

import com.scotiabank.middleware.audit.dto.request.AuditRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/audit")
@Slf4j
public class AuditController {

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void registerAudit(@RequestBody AuditRequest request) {
        log.info(
                "Audit event received. requestId={}, transactionId={}, service={}, operation={}, method={}, uri={}, statusCode={}, elapsedTimeMs={}",
                request.requestId(),
                request.transactionId(),
                request.serviceName(),
                request.operation(),
                request.method(),
                request.uri(),
                request.statusCode(),
                request.elapsedTimeMs()
        );
    }
}