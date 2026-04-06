package com.factuinjaz.society.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Factu-Injaz Society Service API")
                        .version("1.0.0")
                        .description("Microservice for managing Society configuration, Clients and Suppliers")
                        .contact(new Contact()
                                .name("Factu-Injaz Team")));
    }
}
