package com.nhnacademy.flightmcp.client.dto;

import org.springframework.context.annotation.Description;

/**
 * 공항 정보 DTO.
 *
 * <p>공공 항공 API 응답에서 파싱되며, {@link com.nhnacademy.flightmcp.tool.AirportListTool}을 통해
 * LLM에 공항 코드 목록으로 전달된다.
 *
 * @param airportId   공항 코드 (예: {@code NAARKSS} = 김포)
 * @param airportName 공항 이름 (예: 김포)
 */
public record AirPortDto(
        @Description("공항 아이디")
        String airportId,
        @Description("공항 이름")
        String airportName
) {}
