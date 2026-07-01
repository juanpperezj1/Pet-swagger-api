package com.scotiabank.middleware.petcommand.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI petQueryOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Pet Command Service API")
                        .version("1.0.0")
                        .description("Command and integration middleware API responsible for business operations and external Petstore communication."));
    }
}