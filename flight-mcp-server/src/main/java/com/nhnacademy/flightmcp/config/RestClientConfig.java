package com.nhnacademy.flightmcp.config;

import com.nhnacademy.flightmcp.properties.FlyProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * 공공 항공 API 호출용 {@link RestClient} 빈 설정.
 *
 * <p>{@code fly.base-url}을 기본 URL로 설정하여 {@link com.nhnacademy.flightmcp.client.FlyClient}에 주입한다.
 */
@Configuration
public class RestClientConfig {

    /**
     * @param flyProperties {@code fly.base-url} 값을 포함한 프로퍼티
     * @return 기본 URL이 설정된 {@link RestClient}
     */
    @Bean
    RestClient restClient(FlyProperties flyProperties) {
        return RestClient.create(flyProperties.getBaseUrl());
    }
}
