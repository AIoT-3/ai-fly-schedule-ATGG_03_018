package com.nhnacademy.flightmcp.tool;

import com.nhnacademy.flightmcp.client.FlyClient;
import com.nhnacademy.flightmcp.client.dto.AirPortDto;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AirportListTool {

    private final FlyClient flyClient;

    @Tool(description = "사용 가능한 공항 목록을 조회합니다. 공항 아이디와 공항 이름을 반환합니다. 항공편 검색 전에 공항 아이디를 확인할 때 사용하세요.")
    public List<AirPortDto> getAirportList() {
        return flyClient.getAirportList();
    }
}
