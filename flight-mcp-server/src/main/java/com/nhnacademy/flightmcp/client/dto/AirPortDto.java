package com.nhnacademy.flightmcp.client.dto;

import org.springframework.context.annotation.Description;

public record AirPortDto(
        @Description("공항 아이디")
        String airportId,
        @Description("공항 이름")
        String airportName
) {}
