package com.scotiabank.middleware.petquery.infrastructure.client;

import com.scotiabank.middleware.petquery.dto.response.PetResponse;
import com.scotiabank.middleware.petquery.exception.ExternalApiException;
import com.scotiabank.middleware.petquery.exception.PetNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.scotiabank.middleware.petquery.util.TraceHeaders;

@Component
@RequiredArgsConstructor
public class PetCommandClient {

    private final RestClient restClient;

    @Value("${services.pet-command-service.base-url}")
    private String petCommandBaseUrl;

    @Retry(name = "petCommandService", fallbackMethod = "getPetByIdFallback")
    @CircuitBreaker(name = "petCommandService", fallbackMethod = "getPetByIdFallback")
    public PetResponse getPetById(Long petId) {
        try {
            return restClient.get()
                            .uri(petCommandBaseUrl + "/internal/pets/{petId}", petId)
                            .headers(TraceHeaders::addTraceHeaders)
                            .retrieve()
                            .body(PetResponse.class);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new PetNotFoundException(petId);
        } catch (RestClientException exception) {
            throw new ExternalApiException("Error consuming pet-command-service");
        }
    }

    private PetResponse getPetByIdFallback(Long petId, Throwable throwable) {
        if (throwable instanceof PetNotFoundException petNotFoundException) {
            throw petNotFoundException;
        }

        throw new ExternalApiException(
                "pet-command-service is temporarily unavailable. Fallback executed for petId: " + petId
        );
    }
}