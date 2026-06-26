package com.nhnacademy.flightmcp.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * {@code application.yml}의 {@code fly.*} 프로퍼티 바인딩 클래스.
 *
 * <p>{@link com.nhnacademy.flightmcp.client.FlyClient}와
 * {@link com.nhnacademy.flightmcp.config.RestClientConfig}에서 공공 API 접속 정보를 참조한다.
 *
 * <ul>
 *   <li>{@code fly.base-url} — 공공 API 기본 URL</li>
 *   <li>{@code fly.schedule-url} — 항공편 스케줄 엔드포인트</li>
 *   <li>{@code fly.airport-url} — 공항 목록 엔드포인트</li>
 *   <li>{@code fly.airline-url} — 항공사 목록 엔드포인트</li>
 *   <li>{@code fly.service-key} — 공공데이터포털 인증 키</li>
 * </ul>
 */
@Component
@ConfigurationProperties(prefix = "fly")
@Data
public class FlyProperties {
    private String baseUrl;
    private String scheduleUrl;
    private String airportUrl;
    private String airlineUrl;
    private String serviceKey;
}
