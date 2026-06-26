package com.nhnacademy.flightmcp.config;

import com.nhnacademy.flightmcp.properties.FlyProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    RestClient restClient(FlyProperties flyProperties) {
        return RestClient.create(flyProperties.getBaseUrl());
    }
}
