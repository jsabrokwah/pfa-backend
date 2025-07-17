package com.personal_finance.personal_finance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${app.swagger.server-url}")
    private String serverUrl;

    @Bean
    public OpenAPI customOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl(serverUrl);
        devServer.setDescription("Server URL for the Personal Finance API");

        Info info = new Info()
                .title("Personal Finance API")
                .version("1.0")
                .description("API documentation for the Personal Finance Demo application. " +
                        "This application helps users manage their income and expenses, " +
                        ", their budgets, pots, and view financial summaries and recurring bills.");

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer));
    }
}