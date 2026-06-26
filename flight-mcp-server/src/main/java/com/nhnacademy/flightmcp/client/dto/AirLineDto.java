package com.nhnacademy.flightmcp.client.dto;

import org.springframework.context.annotation.Description;

/**
 * 항공사 정보 DTO.
 *
 * <p>공공 항공 API 응답에서 파싱되며, {@link com.nhnacademy.flightmcp.tool.AirlineListTool}을 통해
 * LLM에 항공사 코드 목록으로 전달된다.
 *
 * @param airlineId   항공사 코드 (예: {@code OZ})
 * @param airlineName 항공사 이름 (예: 아시아나항공)
 */
public record AirLineDto(
        @Description("항공사 아이디")
        String airlineId,
        @Description("항공사 이름")
        String airlineName
) {}
