package com.nhnacademy.flightmvc.client.dto;

import org.springframework.context.annotation.Description;

/**
 * 항공사 정보 DTO.
 *
 * <p>flight-mcp-server {@code GET /api/airlines} 응답 항목이다.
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
