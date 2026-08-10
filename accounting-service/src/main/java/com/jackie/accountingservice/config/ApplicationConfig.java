package com.jackie.accountingservice.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ApplicationConfig {

    @Bean("propertyRestClient")
    public RestClient propertyRestClient(
            @Value("${property-service.base-url}") String baseUrl) {
        return client(baseUrl);
    }

    @Bean("tenancyRestClient")
    public RestClient tenancyRestClient(
            @Value("${tenancy-service.base-url}") String baseUrl) {
        return client(baseUrl);
    }

    @Bean("workOrderRestClient")
    public RestClient workOrderRestClient(
            @Value("${work-order-service.base-url}") String baseUrl) {
        return client(baseUrl);
    }

    @Bean
    public Clock clock(@Value("${app.time-zone}") String timeZone) {
        return Clock.system(ZoneId.of(timeZone));
    }

    private RestClient client(String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestInterceptor(forwardAuthorization())
                .build();
    }

    private ClientHttpRequestInterceptor forwardAuthorization() {
        return (request, body, execution) -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                HttpServletRequest currentRequest = attributes.getRequest();
                String authorization = currentRequest.getHeader(HttpHeaders.AUTHORIZATION);
                if (StringUtils.hasText(authorization)) {
                    request.getHeaders().set(HttpHeaders.AUTHORIZATION, authorization);
                }
            }
            return execution.execute(request, body);
        };
    }
}
