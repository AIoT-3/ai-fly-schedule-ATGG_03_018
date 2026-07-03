package com.nhnacademy.flightmcp.tool;

import com.nhnacademy.flightmcp.client.FlyClient;
import com.nhnacademy.flightmcp.client.dto.FlyScheduleDto;
import lombok.RequiredArgsConstructor;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 항공편 스케줄 검색 MCP 툴.
 *
 * <p>LLM이 공항 코드와 날짜를 확보한 뒤 실제 항공편 데이터를 가져오기 위해 호출하는 핵심 툴이다.
 * A2A 흐름에서 보통 {@code getAirportList} 툴 호출 이후에 실행된다.
 * {@code @McpTool}이 붙은 메서드는 Spring AI의 MCP 어노테이션 스캐너가 자동으로 감지해 MCP 서버에 등록한다.
 *
 * <pre>
 * [A2A 호출 순서 예시]
 * 1. getAirportList()          — 공항 코드 목록 확인
 * 2. searchFlightSchedule()    — 공항 코드 + 날짜로 항공편 조회  ← 여기
 * </pre>
 */
@Component
@RequiredArgsConstructor
public class FlightScheduleTool {

    private final FlyClient flyClient;

    /**
     * 출발/도착 공항 코드와 날짜로 국내 항공편 스케줄을 검색한다.
     *
     * @param depAirportId 출발 공항 코드 (예: {@code NAARKJJ} = 광주)
     * @param arrAirportId 도착 공항 코드 (예: {@code NAARKPC} = 제주)
     * @param depPlandTime 출발 날짜 {@code yyyyMMdd} 형식 (예: {@code 20260626})
     * @return 항공편 스케줄 목록
     */
    @McpTool(description = "출발 공항 아이디, 도착 공항 아이디, 날짜로 국내 항공편 스케줄을 검색합니다. 공항 아이디는 airportId 값을 그대로 사용하세요.")
    public List<FlyScheduleDto> searchFlightSchedule(
            @McpToolParam(description = "출발 공항 아이디. airportId 값 사용 (예: NAARKJJ=광주, NAARKPC=제주)") String depAirportId,
            @McpToolParam(description = "도착 공항 아이디. airportId 값 사용 (예: NAARKJJ=광주, NAARKPC=제주)") String arrAirportId,
            @McpToolParam(description = "출발 날짜 yyyyMMdd 형식 (예: 20260626)") String depPlandTime
    ) {
        return flyClient.getFlyScheduleList(depAirportId, arrAirportId, depPlandTime);
    }
}
