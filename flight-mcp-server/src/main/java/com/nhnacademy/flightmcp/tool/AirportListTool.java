package com.nhnacademy.flightmcp.tool;

import com.nhnacademy.flightmcp.client.FlyClient;
import com.nhnacademy.flightmcp.client.dto.AirPortDto;
import lombok.RequiredArgsConstructor;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 공항 목록 조회 MCP 툴.
 *
 * <p>LLM이 사용자의 출발/도착 지명을 공항 코드로 변환하기 위해
 * {@code searchFlightSchedule} 호출 전에 먼저 이 툴을 호출한다.
 * {@code @McpTool}이 붙은 메서드는 Spring AI의 MCP 어노테이션 스캐너가 자동으로 감지해 MCP 서버에 등록한다.
 */
@Component
@RequiredArgsConstructor
public class AirportListTool {

    private final FlyClient flyClient;

    /**
     * 사용 가능한 공항 목록을 반환한다.
     *
     * @return 공항 코드·이름 목록
     */
    @McpTool(description = "사용 가능한 공항 목록을 조회합니다. 공항 아이디와 공항 이름을 반환합니다. 항공편 검색 전에 공항 아이디를 확인할 때 사용하세요.")
    public List<AirPortDto> getAirportList() {
        return flyClient.getAirportList();
    }
}
