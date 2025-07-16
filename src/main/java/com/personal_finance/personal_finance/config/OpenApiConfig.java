package com.personal_finance.personal_finance.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development Server")
                        // new Server().url("https://api.yourdomain.com").description("Production Server")
                ))

                .info(new Info()
                        .title("Personal Finance Demo API")
                        .version("1.0.0")
                        .description("API documentation for the Personal Finance Demo application. " +
                                "This application helps users manage their income and expenses, " +
                                ", their budgets, pots, and view financial summaries and recurring bills.")
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")))

                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("Bearer")
                                .bearerFormat("JWT")
                                .description("Enter JWT Bearer token **_only_**")))

                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}