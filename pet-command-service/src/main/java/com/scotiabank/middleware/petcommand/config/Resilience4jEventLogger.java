package com.scotiabank.middleware.petcommand.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class Resilience4jEventLogger {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;

    @PostConstruct
    public void registerEvents() {
        circuitBreakerRegistry.getAllCircuitBreakers()
                .forEach(circuitBreaker ->
                        circuitBreaker.getEventPublisher()
                                .onStateTransition(event ->
                                        log.warn("CircuitBreaker state transition. name={}, transition={}",
                                                event.getCircuitBreakerName(),
                                                event.getStateTransition()
                                        )
                                )
                                .onError(event ->
                                        log.error("CircuitBreaker error recorded. name={}, duration={}, throwable={}",
                                                event.getCircuitBreakerName(),
                                                event.getElapsedDuration(),
                                                event.getThrowable().toString()
                                        )
                                )
                                .onCallNotPermitted(event ->
                                        log.warn("CircuitBreaker call not permitted. name={}",
                                                event.getCircuitBreakerName()
                                        )
                                )
                );

        retryRegistry.getAllRetries()
                .forEach(retry ->
                        retry.getEventPublisher()
                                .onRetry(event ->
                                        log.warn("Retry attempt. name={}, attempt={}, lastThrowable={}",
                                                event.getName(),
                                                event.getNumberOfRetryAttempts(),
                                                event.getLastThrowable() != null
                                                        ? event.getLastThrowable().toString()
                                                        : "none"
                                        )
                                )
                                .onError(event ->
                                        log.error("Retry exhausted. name={}, attempts={}, throwable={}",
                                                event.getName(),
                                                event.getNumberOfRetryAttempts(),
                                                event.getLastThrowable() != null
                                                        ? event.getLastThrowable().toString()
                                                        : "none"
                                        )
                                )
                );
    }
}