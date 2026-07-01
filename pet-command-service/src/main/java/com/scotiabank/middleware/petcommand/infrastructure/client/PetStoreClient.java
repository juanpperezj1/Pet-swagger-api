package com.scotiabank.middleware.petcommand.infrastructure.client;

import com.scotiabank.middleware.petcommand.dto.external.PetStorePetResponse;
import com.scotiabank.middleware.petcommand.exception.ExternalApiException;
import com.scotiabank.middleware.petcommand.exception.PetNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class PetStoreClient {

    private final RestClient restClient;

    @Value("${external.petstore.base-url}")
    private String petstoreBaseUrl;

    @Retry(name = "petstoreService", fallbackMethod = "getPetByIdFallback")
    @CircuitBreaker(name = "petstoreService", fallbackMethod = "getPetByIdFallback")
    public PetStorePetResponse getPetById(Long petId) {
        try {
            return restClient.get()
                    .uri(petstoreBaseUrl + "/pet/{petId}", petId)
                    .retrieve()
                    .body(PetStorePetResponse.class);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new PetNotFoundException(petId);
        } catch (RestClientException exception) {
            throw new ExternalApiException("Error consuming Petstore API");
        }
    }

    private PetStorePetResponse getPetByIdFallback(Long petId, Throwable throwable) {
        if (throwable instanceof PetNotFoundException petNotFoundException) {
            throw petNotFoundException;
        }

        throw new ExternalApiException(
                "Petstore API is temporarily unavailable. Fallback executed for petId: " + petId
        );
    }
}