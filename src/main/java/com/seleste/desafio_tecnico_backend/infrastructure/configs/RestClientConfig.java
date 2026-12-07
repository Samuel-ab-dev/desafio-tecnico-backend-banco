package com.seleste.desafio_tecnico_backend.infrastructure.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient authorizationRestClient(
            @Value("${authorization.url}") String authorizationUrl) {

        return RestClient.builder()
                .baseUrl(authorizationUrl)
                .build();
    }

    @Bean
    public RestClient notificationRestClient(
            @Value("${notification.url}") String notificationUrl) {

        return RestClient.builder()
                .baseUrl(notificationUrl)
                .build();
    }
}
