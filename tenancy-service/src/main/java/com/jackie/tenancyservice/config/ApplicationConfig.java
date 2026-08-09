package com.jackie.tenancyservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ApplicationConfig {

    @Bean
    public RestClient propertyRestClient(
            @Value("${property-service.base-url}") String propertyServiceBaseUrl) {
        return RestClient.builder()
                .baseUrl(propertyServiceBaseUrl)
                .build();
    }

    @Bean
    public Clock clock(@Value("${app.time-zone}") String timeZone) {
        return Clock.system(ZoneId.of(timeZone));
    }
}
