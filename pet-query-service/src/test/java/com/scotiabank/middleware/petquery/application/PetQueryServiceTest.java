package com.scotiabank.middleware.petquery.application;

import com.scotiabank.middleware.petquery.dto.response.PetResponse;
import com.scotiabank.middleware.petquery.infrastructure.client.PetCommandClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetQueryServiceTest {

    @Mock
    private PetCommandClient petCommandClient;

    @InjectMocks
    private PetQueryService petQueryService;

    @Test
    void shouldReturnPetById() {
        when(petCommandClient.getPetById(1L))
                .thenReturn(new PetResponse(1L, "doggie", "available"));

        PetResponse response = petQueryService.getPetById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("doggie");
        assertThat(response.status()).isEqualTo("available");
    }
}