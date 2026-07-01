package com.scotiabank.middleware.petquery.config;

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
                        .title("Pet Query Service API")
                        .version("1.0.0")
                        .description("Public middleware query API for pet information. Entry point for external consumers."));
    }
}