package com.scotiabank.middleware.petcommand.application;

import com.scotiabank.middleware.petcommand.dto.external.PetStorePetResponse;
import com.scotiabank.middleware.petcommand.dto.request.PetRequest;
import com.scotiabank.middleware.petcommand.dto.response.CreatePetResponse;
import com.scotiabank.middleware.petcommand.dto.response.PetResponse;
import com.scotiabank.middleware.petcommand.infrastructure.client.PetStoreClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetCommandServiceTest {

    @Mock
    private PetStoreClient petStoreClient;

    @InjectMocks
    private PetCommandService petCommandService;

    @Test
    void shouldReturnPetById() {
        when(petStoreClient.getPetById(1L))
                .thenReturn(new PetStorePetResponse(1L, "dog", "available"));

        PetResponse response = petCommandService.getPetById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("dog");
        assertThat(response.status()).isEqualTo("available");
    }

    @Test
    void shouldCreatePetTransaction() {
        PetRequest request = new PetRequest(10000023L, "available", "testingPet1");

        CreatePetResponse response = petCommandService.createPet(request);

        assertThat(response.transactionId()).isNotNull();
        assertThat(response.dateCreated()).isNotNull();
        assertThat(response.status()).isEqualTo("available");
        assertThat(response.name()).isEqualTo("testingPet1");
    }
}