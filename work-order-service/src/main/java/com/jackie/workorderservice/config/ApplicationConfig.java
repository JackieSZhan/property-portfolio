package com.jackie.workorderservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ApplicationConfig {

    @Bean
    public RestClient propertyRestClient(
            @Value("${property-service.base-url}") String propertyServiceBaseUrl) {
        return RestClient.builder()
                .baseUrl(propertyServiceBaseUrl)
                .build();
    }
}
