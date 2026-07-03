package com.nhnacademy.flightmvc.controller;

import com.nhnacademy.flightmvc.client.dto.FlightQueryDto;
import com.nhnacademy.flightmvc.client.dto.FlyScheduleDto;
import com.nhnacademy.flightmvc.service.FlightAgentService;
import com.nhnacademy.flightmvc.service.FlightNlpService;
import com.nhnacademy.flightmvc.service.McpFlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 자연어 항공편 검색 REST API 컨트롤러.
 *
 * <p>두 가지 검색 방식을 제공하며, 요청 시 {@code model} 필드로 Gemini 또는 Ollama를 선택할 수 있다.
 *
 * <ul>
 *   <li><b>Coordinator</b> ({@code POST /api/nl-search/search}) —
 *       LLM이 자연어에서 파라미터를 추출하고, Java 코드가 MCP 서버를 직접 호출한다.</li>
 *   <li><b>A2A</b> ({@code POST /api/nl-search/search/a2a}) —
 *       LLM이 MCP 툴을 스스로 호출하여 결과를 구조화된 JSON으로 반환한다.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/nl-search")
@RequiredArgsConstructor
public class NlSearchController {

    private final FlightNlpService flightNlpService;
    private final McpFlightService mcpFlightService;
    private final FlightAgentService flightAgentService;

    /**
     * @param message 사용자 자연어 입력
     * @param model   사용할 AI 모델 ("gemini" 또는 "ollama", 기본값 gemini)
     */
    record SearchRequest(String message, String model) {}

    /**
     * Coordinator 방식: LLM이 파라미터 추출 → Java가 MCP 서버 직접 호출 → 항공사별 그룹 결과 반환.
     *
     * @return {@code success}, {@code extractedParams}(추출된 공항·날짜), {@code data}(항공사별 항공편 목록)
     */
    @PostMapping("/search")
    public Map<String, Object> searchByCoordinator(@RequestBody SearchRequest request) {
        FlightQueryDto query = flightNlpService.extractFlightQuery(request.message(), request.model());
        List<FlyScheduleDto> flights = mcpFlightService.searchFlightsByIds(
                query.depAirportId(), query.arrAirportId(), query.depPlandTime()
        );
        Map<String, List<FlyScheduleDto>> grouped = flights.stream()
                .collect(Collectors.groupingBy(FlyScheduleDto::airlineName));

        return Map.of(
                "success", true,
                "extractedParams", query,
                "data", grouped
        );
    }

    /**
     * A2A 방식: LLM이 MCP 툴을 자율 호출 → 결과를 항공사별 그룹으로 반환.
     *
     * @return {@code success}, {@code data}(항공사별 항공편 목록)
     */
    @PostMapping("/search/a2a")
    public Map<String, Object> searchByA2A(@RequestBody SearchRequest request) {
        // AI가 MCP 툴콜까지 알아서 처리해서 완성된 항공편 리스트를 바로 받음
        List<FlyScheduleDto> flights = flightAgentService.chat(request.message(), request.model());
        // 항공사명을 key로 항공편들을 그룹핑
        Map<String, List<FlyScheduleDto>> grouped = flights.stream()
                .collect(Collectors.groupingBy(FlyScheduleDto::airlineName));
        // Coordinator와 달리 추출 파라미터를 자바가 모르므로 data만 반환
        return Map.of(
                "success", true,
                "data", grouped
        );
    }
}