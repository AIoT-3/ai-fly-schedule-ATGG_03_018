package com.nhnacademy.flightmvc.client;

import com.nhnacademy.flightmvc.client.dto.AirLineDto;
import com.nhnacademy.flightmvc.client.dto.AirPortDto;
import com.nhnacademy.flightmvc.client.dto.FlyScheduleDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * flight-mcp-server의 REST API를 호출하는 HTTP 클라이언트.
 *
 * <p>Spring AI MCP(SSE) 채널과는 별개로, {@code FlightNlpService}와 {@code McpFlightService}에서
 * 공항·항공사 목록 조회 및 항공편 검색에 직접 사용된다.
 *
 * <pre>
 * [flow]
 * NlSearchController
 *   └─ FlightNlpService   → getAirportList()  : AI 파라미터 추출용 공항 코드 목록
 *   └─ McpFlightService   → getFlightList()   : 추출된 파라미터로 항공편 조회
 * </pre>
 *
 * @see com.nhnacademy.flightmvc.service.FlightNlpService
 * @see com.nhnacademy.flightmvc.service.McpFlightService
 */
@Component
public class McpServerClient {

    private final RestClient restClient;

    /**
     * @param mcpServerUrl {@code application.yml}의 {@code mcp.server.url} 값 (예: http://localhost:9100)
     */
    public McpServerClient(@Value("${mcp.server.url}") String mcpServerUrl) {
        this.restClient = RestClient.create(mcpServerUrl);
    }

    /**
     * 전체 공항 목록을 반환한다.
     *
     * <p>{@code FlightNlpService}가 사용자 자연어에서 공항 코드를 추출할 때 AI 프롬프트에 주입하기 위해 호출한다.
     *
     * @return 공항 ID·이름 목록 ({@code GET /api/airports})
     */
    public List<AirPortDto> getAirportList() {
        return restClient.get()
                .uri("/api/airports")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    /**
     * 전체 항공사 목록을 반환한다.
     *
     * @return 항공사 ID·이름 목록 ({@code GET /api/airlines})
     */
    public List<AirLineDto> getAirlineList() {
        return restClient.get()
                .uri("/api/airlines")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    /**
     * 출발/도착 공항 코드와 날짜로 항공편 스케줄을 조회한다.
     *
     * <p>{@code McpFlightService}가 AI가 추출한 파라미터를 받아 실제 항공편 데이터를 가져올 때 호출한다.
     *
     * @param depAirportId  출발 공항 코드 (예: {@code GMP})
     * @param arrAirportId  도착 공항 코드 (예: {@code CJU})
     * @param depPlandTime  출발 날짜 {@code yyyyMMdd} 형식 (예: {@code 20260627})
     * @return 항공편 스케줄 목록 ({@code GET /api/flights})
     */
    public List<FlyScheduleDto> getFlightList(String depAirportId, String arrAirportId, String depPlandTime) {
        return restClient.get()
                .uri("/api/flights?depAirportId={dep}&arrAirportId={arr}&depPlandTime={date}",
                        depAirportId, arrAirportId, depPlandTime)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}