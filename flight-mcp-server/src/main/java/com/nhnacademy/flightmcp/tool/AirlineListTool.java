package com.nhnacademy.flightmcp.tool;

import com.nhnacademy.flightmcp.client.FlyClient;
import com.nhnacademy.flightmcp.client.dto.AirLineDto;
import lombok.RequiredArgsConstructor;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 항공사 목록 조회 MCP 툴.
 *
 * <p>LLM이 공항 코드 기반으로 항공편을 검색하기 전에 항공사 ID를 확인할 때 호출한다.
 * {@code @McpTool}이 붙은 메서드는 Spring AI의 MCP 어노테이션 스캐너가 자동으로 감지해 MCP 서버에 등록한다.
 */
@Component
@RequiredArgsConstructor
public class AirlineListTool {

    private final FlyClient flyClient;

    /**
     * 운항 중인 항공사 목록을 반환한다.
     *
     * @return 항공사 ID·이름 목록
     */
    @McpTool(description = "운항 중인 항공사 목록을 조회합니다. 항공사 아이디와 이름을 반환합니다.")
    public List<AirLineDto> getAirlineList() {
        return flyClient.getAirLineList();
    }
}
