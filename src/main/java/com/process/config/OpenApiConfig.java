package com.process.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI processManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Process Management API")
                        .description("REST API for managing process cards, steps, parameters, and dependencies")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Process Management Team")
                                .email("support@process.com")));
    }
}
