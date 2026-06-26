package com.nhnacademy.flightmcp.controller;

import com.nhnacademy.flightmcp.client.FlyClient;
import com.nhnacademy.flightmcp.client.dto.AirLineDto;
import com.nhnacademy.flightmcp.client.dto.AirPortDto;
import com.nhnacademy.flightmcp.client.dto.FlyScheduleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 항공 데이터 REST API 컨트롤러.
 *
 * <p>MCP 툴과 별개로, {@code flight-mvc}의 {@code McpServerClient}가
 * 직접 HTTP로 데이터를 조회할 때 사용하는 엔드포인트를 제공한다.
 *
 * <ul>
 *   <li>{@code GET /api/airports} — 전체 공항 목록</li>
 *   <li>{@code GET /api/airlines} — 전체 항공사 목록</li>
 *   <li>{@code GET /api/flights} — 항공편 스케줄 검색</li>
 * </ul>
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FlightDataController {

    private final FlyClient flyClient;

    /** 전체 공항 목록을 반환한다. */
    @GetMapping("/airports")
    public List<AirPortDto> getAirports() {
        return flyClient.getAirportList();
    }

    /** 전체 항공사 목록을 반환한다. */
    @GetMapping("/airlines")
    public List<AirLineDto> getAirlines() {
        return flyClient.getAirLineList();
    }

    /**
     * 출발/도착 공항 코드와 날짜로 항공편 스케줄을 조회한다.
     *
     * @param depAirportId  출발 공항 코드 (예: {@code NAARKJJ})
     * @param arrAirportId  도착 공항 코드 (예: {@code NAARKPC})
     * @param depPlandTime  출발 날짜 {@code yyyyMMdd} 형식 (예: {@code 20260627})
     */
    @GetMapping("/flights")
    public List<FlyScheduleDto> getFlights(
            @RequestParam String depAirportId,
            @RequestParam String arrAirportId,
            @RequestParam String depPlandTime) {
        return flyClient.getFlyScheduleList(depAirportId, arrAirportId, depPlandTime);
    }
}