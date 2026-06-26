package com.nhnacademy.flightmvc.client.dto;

import org.springframework.context.annotation.Description;

/**
 * 공항 정보 DTO.
 *
 * <p>flight-mcp-server {@code GET /api/airports} 응답 항목이며,
 * {@link com.nhnacademy.flightmvc.service.FlightNlpService}가 AI 프롬프트에 공항 코드 목록을 주입할 때 사용한다.
 *
 * @param airportId   공항 코드 (예: {@code NAARKSS} = 김포)
 * @param airportName 공항 이름 (예: 김포)
 */
public record AirPortDto (
        @Description("공항 아이디")
        String airportId,
        @Description("공항 이름")
        String airportName
){}
