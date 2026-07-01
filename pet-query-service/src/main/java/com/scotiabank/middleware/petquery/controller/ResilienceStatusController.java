package com.scotiabank.middleware.petquery.controller;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ResilienceStatusController {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;

    @GetMapping("/internal/resilience/status")
    public Map<String, Object> getStatus() {
        var circuitBreaker = circuitBreakerRegistry.circuitBreaker("petCommandService");
        var retry = retryRegistry.retry("petCommandService");

        return Map.of(
                "circuitBreakerName", circuitBreaker.getName(),
                "circuitBreakerState", circuitBreaker.getState().name(),
                "failureRate", circuitBreaker.getMetrics().getFailureRate(),
                "bufferedCalls", circuitBreaker.getMetrics().getNumberOfBufferedCalls(),
                "failedCalls", circuitBreaker.getMetrics().getNumberOfFailedCalls(),
                "successfulCalls", circuitBreaker.getMetrics().getNumberOfSuccessfulCalls(),
                "retryName", retry.getName()
        );
    }
}