package com.nhnacademy.flightmvc.service;

import com.nhnacademy.flightmvc.client.McpServerClient;
import com.nhnacademy.flightmvc.client.dto.AirLineDto;
import com.nhnacademy.flightmvc.client.dto.AirPortDto;
import com.nhnacademy.flightmvc.client.dto.FlyScheduleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 항공편·공항·항공사 조회 비즈니스 로직 서비스.
 *
 * <p>{@link McpServerClient}를 감싸고, 공항명 해석·날짜 변환·시간/가격 필터링 등
 * 도메인 처리를 담당한다.
 *
 * <ul>
 *   <li>공항명(한글)이나 코드 모두 {@code departure}/{@code arrival}로 받을 수 있도록
 *       {@link #resolveAirportId}가 자동 변환한다.</li>
 *   <li>{@code "오늘"}/{@code "내일"}/{@code "모레"} 같은 상대 날짜를 {@link #parseDate}가
 *       {@code yyyyMMdd}로 변환한다.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class McpFlightService {

    private final McpServerClient mcpServerClient;

    /** 전체 공항 목록을 반환한다. */
    public List<AirPortDto> getAirportList() {
        return mcpServerClient.getAirportList();
    }

    /** 전체 항공사 목록을 반환한다. */
    public List<AirLineDto> getAirlineList() {
        return mcpServerClient.getAirlineList();
    }

    /**
     * 공항명(또는 코드)과 날짜로 항공편을 검색한다.
     *
     * <p>공항명은 {@link #resolveAirportId}로 코드로 변환되고,
     * 날짜는 {@link #parseDate}로 {@code yyyyMMdd}로 변환된다.
     *
     * @param departure 출발 공항명 또는 코드
     * @param arrival   도착 공항명 또는 코드
     * @param date      날짜 ({@code yyyyMMdd} 또는 {@code 오늘}/{@code 내일}/{@code 모레})
     */
    public List<FlyScheduleDto> searchFlights(String departure, String arrival, String date) {
        List<AirPortDto> airports = mcpServerClient.getAirportList();
        String depId = resolveAirportId(departure, airports);
        String arrId = resolveAirportId(arrival, airports);
        return mcpServerClient.getFlightList(depId, arrId, parseDate(date));
    }

    /**
     * AI가 이미 추출한 공항 코드와 날짜로 항공편을 검색한다.
     * 이름 해석이나 날짜 변환 없이 그대로 MCP 서버에 전달한다.
     *
     * @param depAirportId 출발 공항 코드 (예: {@code NAARKSS})
     * @param arrAirportId 도착 공항 코드 (예: {@code NAARKPC})
     * @param depPlandTime 출발 날짜 {@code yyyyMMdd} (예: {@code 20260627})
     */
    public List<FlyScheduleDto> searchFlightsByIds(String depAirportId, String arrAirportId, String depPlandTime) {
        return mcpServerClient.getFlightList(depAirportId, arrAirportId, depPlandTime);
    }

    /**
     * 특정 시각 이후 출발하는 항공편만 필터링하여 반환한다.
     *
     * @param afterTime 기준 시각 ({@code HH:mm} 또는 {@code HHmm}, {@code null}이면 전체 반환)
     */
    public List<FlyScheduleDto> searchFlightsByTime(String departure, String arrival, String date, String afterTime) {
        List<FlyScheduleDto> flights = searchFlights(departure, arrival, date);
        if (afterTime == null || afterTime.isBlank()) return flights;
        String timeDigits = afterTime.replace(":", "");
        return flights.stream()
                .filter(f -> {
                    String dep = f.depPlandTime();
                    if (dep != null && dep.length() >= 4) {
                        return dep.substring(dep.length() - 4).compareTo(timeDigits) >= 0;
                    }
                    return true;
                })
                .toList();
    }

    /**
     * 이코노미 요금 범위로 항공편을 필터링하여 반환한다.
     *
     * @param minPrice 최소 요금 (원, {@code null}이면 하한 없음)
     * @param maxPrice 최대 요금 (원, {@code null}이면 상한 없음)
     */
    public List<FlyScheduleDto> searchFlightsByPrice(String departure, String arrival, String date,
                                                      Integer minPrice, Integer maxPrice) {
        return searchFlights(departure, arrival, date).stream()
                .filter(f -> {
                    try {
                        int price = Integer.parseInt(f.economyCharge());
                        return (minPrice == null || price >= minPrice)
                                && (maxPrice == null || price <= maxPrice);
                    } catch (NumberFormatException e) {
                        return true;
                    }
                })
                .toList();
    }

    /**
     * 공항 이름으로 공항 정보를 조회한다 (부분 일치 허용).
     *
     * @param airportName 공항 이름 (예: {@code 김포})
     * @return 일치하는 공항, 없으면 {@code null}
     */
    public AirPortDto findAirportByName(String airportName) {
        return mcpServerClient.getAirportList().stream()
                .filter(a -> a.airportName().contains(airportName) || airportName.contains(a.airportName()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 항공사 이름으로 항공사 정보를 조회한다 (부분 일치 허용).
     *
     * @param airlineName 항공사 이름 (예: {@code 아시아나})
     * @return 일치하는 항공사, 없으면 {@code null}
     */
    public AirLineDto findAirlineByName(String airlineName) {
        return mcpServerClient.getAirlineList().stream()
                .filter(a -> a.airlineName().contains(airlineName) || airlineName.contains(a.airlineName()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 날짜 문자열을 {@code yyyyMMdd} 형식으로 변환한다.
     * {@code 오늘}/{@code 내일}/{@code 모레}는 상대 날짜로 계산하고,
     * 그 외는 숫자만 추출한다.
     */
    private String parseDate(String dateStr) {
        if (dateStr == null) return null;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDate today = LocalDate.now();
        return switch (dateStr.trim()) {
            case "오늘" -> today.format(fmt);
            case "내일" -> today.plusDays(1).format(fmt);
            case "모레" -> today.plusDays(2).format(fmt);
            default -> dateStr.replaceAll("\\D", "");
        };
    }

    /**
     * 공항명 또는 공항 코드를 실제 공항 ID로 변환한다.
     * 일치하는 공항이 없으면 입력값을 그대로 반환한다.
     */
    private String resolveAirportId(String input, List<AirPortDto> airports) {
        return airports.stream()
                .filter(a -> a.airportName().contains(input) || a.airportId().equalsIgnoreCase(input))
                .map(AirPortDto::airportId)
                .findFirst()
                .orElse(input);
    }
}