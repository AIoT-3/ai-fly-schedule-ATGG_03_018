package com.nhnacademy.flightmcp.client.dto;

import org.springframework.context.annotation.Description;

public record AirLineDto(
        @Description("항공사 아이디")
        String airlineId,
        @Description("항공사 이름")
        String airlineName
) {}
