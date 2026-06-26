package com.nhnacademy.flightmcp.tool;

import com.nhnacademy.flightmcp.client.FlyClient;
import com.nhnacademy.flightmcp.client.dto.AirLineDto;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AirlineListTool {

    private final FlyClient flyClient;

    @Tool(description = "운항 중인 항공사 목록을 조회합니다. 항공사 아이디와 이름을 반환합니다.")
    public List<AirLineDto> getAirlineList() {
        return flyClient.getAirLineList();
    }
}
