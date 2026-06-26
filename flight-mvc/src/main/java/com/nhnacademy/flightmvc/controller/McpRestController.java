package com.nhnacademy.flightmvc.controller;

import com.nhnacademy.flightmvc.client.dto.AirLineDto;
import com.nhnacademy.flightmvc.client.dto.AirPortDto;
import com.nhnacademy.flightmvc.client.dto.FlyScheduleDto;
import com.nhnacademy.flightmvc.service.McpFlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MCP 기반 항공편·공항·항공사 조회 REST API.
 *
 * <p>주로 {@code mcp-test.html} 화면에서 수동 테스트 용도로 사용한다.
 * 자연어 검색은 {@link NlSearchController}가 담당한다.
 *
 * <ul>
 *   <li>{@code GET /api/mcp/flights/search} — 공항명/코드로 항공편 검색</li>
 *   <li>{@code GET /api/mcp/flights/search/time} — 특정 시각 이후 항공편 필터</li>
 *   <li>{@code GET /api/mcp/flights/search/price} — 요금 범위 필터</li>
 *   <li>{@code GET /api/mcp/airports} — 전체 공항 목록</li>
 *   <li>{@code GET /api/mcp/airports/code} — 이름으로 공항 코드 조회</li>
 *   <li>{@code GET /api/mcp/airlines} — 전체 항공사 목록</li>
 *   <li>{@code GET /api/mcp/airlines/id} — 이름으로 항공사 코드 조회</li>
 * </ul>
 *
 * <p>모든 항공편 응답은 항공사명 기준으로 그룹핑하여 반환한다.
 */
@RestController
@RequestMapping("/api/mcp")
@RequiredArgsConstructor
public class McpRestController {

    private final McpFlightService mcpFlightService;

    /**
     * 출발/도착 공항명(또는 코드)과 날짜로 항공편을 검색한다.
     *
     * @param departure 출발 공항명 또는 코드 (예: {@code 김포}, {@code NAARKSS})
     * @param arrival   도착 공항명 또는 코드 (예: {@code 제주})
     * @param date      날짜 ({@code yyyyMMdd}, {@code 오늘}, {@code 내일}, {@code 모레} 허용)
     * @return 항공사명 → 항공편 목록 맵
     */
    @GetMapping("/flights/search")
    public Map<String, List<FlyScheduleDto>> searchFlights(
            @RequestParam String departure,
            @RequestParam String arrival,
            @RequestParam String date) {
        return groupByAirline(mcpFlightService.searchFlights(departure, arrival, date));
    }

    /**
     * 특정 시각 이후 출발하는 항공편만 필터링하여 반환한다.
     *
     * @param afterTime 기준 시각 ({@code HH:mm} 또는 {@code HHmm}, 없으면 전체 반환)
     */
    @GetMapping("/flights/search/time")
    public Map<String, List<FlyScheduleDto>> searchFlightsByTime(
            @RequestParam String departure,
            @RequestParam String arrival,
            @RequestParam String date,
            @RequestParam(required = false) String afterTime) {
        return groupByAirline(mcpFlightService.searchFlightsByTime(departure, arrival, date, afterTime));
    }

    /**
     * 이코노미 요금 범위로 항공편을 필터링하여 반환한다.
     *
     * @param minPrice 최소 요금 (원, 없으면 하한 없음)
     * @param maxPrice 최대 요금 (원, 없으면 상한 없음)
     */
    @GetMapping("/flights/search/price")
    public Map<String, List<FlyScheduleDto>> searchFlightsByPrice(
            @RequestParam String departure,
            @RequestParam String arrival,
            @RequestParam String date,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice) {
        return groupByAirline(mcpFlightService.searchFlightsByPrice(departure, arrival, date, minPrice, maxPrice));
    }

    /** 전체 공항 목록을 반환한다. */
    @GetMapping("/airports")
    public List<AirPortDto> getAirports() {
        return mcpFlightService.getAirportList();
    }

    /**
     * 공항명으로 공항 코드를 조회한다.
     *
     * @param airportName 공항 이름 (부분 일치 허용, 예: {@code 김포})
     */
    @GetMapping("/airports/code")
    public AirPortDto getAirportCode(@RequestParam String airportName) {
        return mcpFlightService.findAirportByName(airportName);
    }

    /** 전체 항공사 목록을 반환한다. */
    @GetMapping("/airlines")
    public List<AirLineDto> getAirlines() {
        return mcpFlightService.getAirlineList();
    }

    /**
     * 항공사명으로 항공사 코드를 조회한다.
     *
     * @param airlineName 항공사 이름 (부분 일치 허용, 예: {@code 아시아나})
     */
    @GetMapping("/airlines/id")
    public AirLineDto getAirlineId(@RequestParam String airlineName) {
        return mcpFlightService.findAirlineByName(airlineName);
    }

    /** 항공편 목록을 항공사명 기준으로 그룹핑한다. */
    private Map<String, List<FlyScheduleDto>> groupByAirline(List<FlyScheduleDto> flights) {
        return flights.stream().collect(Collectors.groupingBy(FlyScheduleDto::airlineName));
    }
}