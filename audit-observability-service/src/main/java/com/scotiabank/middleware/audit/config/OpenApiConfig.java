package com.scotiabank.middleware.audit.config;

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
                        .title("Audit Observability Service API")
                        .version("1.0.0")
                        .description("Audit and observability API for middleware events, metrics and operational visibility."));
    }
}