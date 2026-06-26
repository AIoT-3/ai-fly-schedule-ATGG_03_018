package com.nhnacademy.flightmcp.config;

import com.nhnacademy.flightmcp.tool.AirlineListTool;
import com.nhnacademy.flightmcp.tool.AirportListTool;
import com.nhnacademy.flightmcp.tool.FlightScheduleTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpServerConfig {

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
