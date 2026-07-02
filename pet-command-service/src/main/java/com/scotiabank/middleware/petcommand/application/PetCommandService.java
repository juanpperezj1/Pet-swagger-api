package com.scotiabank.middleware.petcommand.application;

import com.scotiabank.middleware.petcommand.dto.external.PetStorePetResponse;
import com.scotiabank.middleware.petcommand.dto.request.PetRequest;
import com.scotiabank.middleware.petcommand.dto.response.CreatePetResponse;
import com.scotiabank.middleware.petcommand.dto.response.PetResponse;
import com.scotiabank.middleware.petcommand.infrastructure.client.PetStoreClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PetCommandService {

    private final PetStoreClient petStoreClient;
    

    public PetResponse getPetById(Long petId) {
        log.info("Getting pet information from external Petstore. petId={}", petId);

        PetStorePetResponse petStoreResponse = petStoreClient.getPetById(petId);

        return new PetResponse(
                petStoreResponse.id(),
                petStoreResponse.name(),
                petStoreResponse.status()
        );
    }

    public CreatePetResponse createPet(PetRequest request) {
        UUID transactionId = UUID.randomUUID();
        OffsetDateTime dateCreated = OffsetDateTime.now();

        log.info(
                "Creating pet transaction. transactionId={}, petId={}, name={}, status={}",
                transactionId,
                request.id(),
                request.name(),
                request.status()
        );

        return new CreatePetResponse(
                transactionId,
                dateCreated,
                request.status(),
                request.name()
        );
    }
}