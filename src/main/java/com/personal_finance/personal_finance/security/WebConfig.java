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
    private String BACKEND_URL;

    @Value("${FRONTEND_URL}")
    private String FRONTEND_URL;
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(appBaseUrl, BACKEND_URL, "http://pfa-dev-alb-1946659562.eu-west-1.elb.amazonaws.com/", "http://localhost:4200", "http://localhost:3000", FRONTEND_URL)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type")
                .allowCredentials(true);
    }
}