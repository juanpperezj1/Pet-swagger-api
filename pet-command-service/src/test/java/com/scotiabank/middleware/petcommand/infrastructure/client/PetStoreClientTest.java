package com.scotiabank.middleware.petcommand.infrastructure.client;

import com.scotiabank.middleware.petcommand.dto.external.PetStorePetResponse;
import com.scotiabank.middleware.petcommand.exception.PetNotFoundException;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.*;
import org.springframework.web.client.RestClient;
import org.springframework.test.util.ReflectionTestUtils;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.*;

class PetStoreClientTest {

    private static WireMockServer wireMockServer;
    private PetStoreClient petStoreClient;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(9090);
        wireMockServer.start();
        configureFor("localhost", 9090);
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @BeforeEach
    void setUp() {
        petStoreClient = new PetStoreClient(RestClient.builder().build());
        ReflectionTestUtils.setField(
                petStoreClient,
                "petstoreBaseUrl",
                "http://localhost:9090"
        );
    }

    @AfterEach
    void reset() {
        wireMockServer.resetAll();
    }

    @Test
    void shouldReturnPetFromPetstore() {
        stubFor(get(urlEqualTo("/pet/1"))
                .willReturn(okJson("""
                        {
                          "id": 1,
                          "name": "doggie",
                          "status": "available"
                        }
                        """)));

        PetStorePetResponse response = petStoreClient.getPetById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("doggie");
        assertThat(response.status()).isEqualTo("available");

        verify(getRequestedFor(urlEqualTo("/pet/1")));
    }

    @Test
    void shouldThrowPetNotFoundWhenPetstoreReturns404() {
        stubFor(get(urlEqualTo("/pet/999"))
                .willReturn(notFound()));

        assertThatThrownBy(() -> petStoreClient.getPetById(999L))
                .isInstanceOf(PetNotFoundException.class);
    }
}