package com.nhnacademy.flightmcp.config;

import com.nhnacademy.flightmcp.tool.AirlineListTool;
import com.nhnacademy.flightmcp.tool.AirportListTool;
import com.nhnacademy.flightmcp.tool.FlightScheduleTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MCP 툴 등록 설정.
 *
 * <p>Spring AI MCP 서버가 LLM 클라이언트에 노출할 툴 목록을 {@link ToolCallbackProvider}로 묶어 빈으로 등록한다.
 * 등록된 툴은 SSE 연결 시 자동으로 클라이언트에 공개된다.
 *
 * <ul>
 *   <li>{@link AirlineListTool#getAirlineList} — {@code getAirlineList}</li>
 *   <li>{@link AirportListTool#getAirportList} — {@code getAirportList}</li>
 *   <li>{@link FlightScheduleTool#searchFlightSchedule} — {@code searchFlightSchedule}</li>
 * </ul>
 */
@Configuration
public class McpServerConfig {

    /**
     * 3개의 항공 툴을 하나의 {@link ToolCallbackProvider}로 묶어 MCP 서버에 등록한다.
     */
    @Bean
    public ToolCallbackProvider flightTools(
            AirlineListTool airlineListTool,
            AirportListTool airportListTool,
            FlightScheduleTool flightScheduleTool) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(airlineListTool, airportListTool, flightScheduleTool)
                .build();
    }
}
