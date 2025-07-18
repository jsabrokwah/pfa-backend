package com.personal_finance.personal_finance.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.base-url}")
    private String appBaseUrl;

    @Value("${app.backend-url}")
    private String backendUrl;

    @Value("${FRONTEND_URL}")
    private String frontendUrl;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**") // More specific than "/**"
                .allowedOrigins(
                        appBaseUrl,
                        backendUrl,
                        frontendUrl,
                        "http://pfa-dev-alb-1946659562.eu-west-1.elb.amazonaws.com", // No trailing slash!
                        "http://localhost:4200",
                        "http://localhost:3000",
                        "https://staging.d35k5dtnsdl17e.amplifyapp.com" ,
                        "https://pfa.verlockt.com",
                        "https://www.pfa.verlockt.com"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type", "X-Requested-With")
                .allowCredentials(true)
                .maxAge(3600); // Cache CORS preflight for 1 hour
    }
}