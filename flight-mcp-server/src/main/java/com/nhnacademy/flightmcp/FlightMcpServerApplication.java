package com.nhnacademy.flightmcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * flight-mcp-server 애플리케이션 진입점.
 *
 * <p>공공 항공 API를 호출하여 데이터를 제공하는 MCP(Model Context Protocol) 툴 서버다.
 * LLM 클라이언트(flight-mvc)가 SSE({@code /sse})로 연결하면 아래 3개 툴이 노출된다:
 * <ul>
 *   <li>{@code getAirlineList} — 항공사 목록 조회</li>
 *   <li>{@code getAirportList} — 공항 목록 조회</li>
 *   <li>{@code searchFlightSchedule} — 항공편 스케줄 검색</li>
 * </ul>
 * REST API({@code /api/airports}, {@code /api/airlines}, {@code /api/flights})도 함께 제공한다.
 */
@SpringBootApplication
@EnableConfigurationProperties
public class FlightMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlightMcpServerApplication.class, args);
    }
}
