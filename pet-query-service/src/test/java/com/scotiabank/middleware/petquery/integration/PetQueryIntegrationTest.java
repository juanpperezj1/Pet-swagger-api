package com.scotiabank.middleware.petquery.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "services.pet-command-service.base-url=http://localhost:9092"
})
class PetQueryIntegrationTest {

    private static WireMockServer wireMockServer;

    @Autowired
    private MockMvc mockMvc;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(9092);
        wireMockServer.start();
        configureFor("localhost", 9092);
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @AfterEach
    void resetWireMock() {
        wireMockServer.resetAll();
    }

    @Test
    void shouldReturnPetFromCommandService() throws Exception {
        stubFor(com.github.tomakehurst.wiremock.client.WireMock.get(urlEqualTo("/internal/pets/1"))
                .willReturn(okJson("""
                        {
                          "id": 1,
                          "name": "doggie",
                          "status": "available"
                        }
                        """)));

        mockMvc.perform(get("/api/pet/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("doggie"))
                .andExpect(jsonPath("$.status").value("available"));

        verify(getRequestedFor(urlEqualTo("/internal/pets/1")));
    }

    @Test
    void shouldReturnNotFoundWhenCommandServiceReturns404() throws Exception {
        stubFor(com.github.tomakehurst.wiremock.client.WireMock.get(urlEqualTo("/internal/pets/999"))
                .willReturn(notFound()));

        mockMvc.perform(get("/api/pet/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PET_NOT_FOUND"));
    }
}