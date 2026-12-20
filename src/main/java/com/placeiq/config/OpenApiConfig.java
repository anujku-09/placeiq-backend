package com.placeiq.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Springdoc OpenAPI metadata for interactive Swagger UI documentation.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI placeIqOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("PlaceIQ API")
                        .version("1.0.0")
                        .description("Campus Placement Drive & Eligibility Engine REST API")
                        .contact(new Contact().name("PlaceIQ Engineering")));
    }
}
