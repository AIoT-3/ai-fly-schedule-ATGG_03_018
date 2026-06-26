package com.nhnacademy.flightmvc.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * AI가 사용자 자연어에서 추출한 항공편 검색 파라미터.
 *
 * <p>{@link com.nhnacademy.flightmvc.service.FlightNlpService}가 {@code ChatClient.entity()}를 통해
 * JSON으로 역직렬화하며, 이후 {@link com.nhnacademy.flightmvc.service.McpFlightService#searchFlightsByIds}에 전달된다.
 *
 * @param depAirportId  AI가 추출한 출발 공항 코드 (예: {@code NAARKSS})
 * @param arrAirportId  AI가 추출한 도착 공항 코드 (예: {@code NAARKPC})
 * @param depPlandTime  AI가 변환한 출발 날짜 {@code yyyyMMdd} 형식 (예: {@code 20260627})
 */
public record FlightQueryDto(
        @JsonProperty("depAirportId")
        @JsonPropertyDescription("출발 공항 아이디 (예: GMP, ICN, CJU)")
        String depAirportId,

        @JsonProperty("arrAirportId")
        @JsonPropertyDescription("도착 공항 아이디 (예: GMP, ICN, CJU)")
        String arrAirportId,

        @JsonProperty("depPlandTime")
        @JsonPropertyDescription("출발 날짜 yyyyMMdd 형식 (예: 20260625)")
        String depPlandTime
) {}
