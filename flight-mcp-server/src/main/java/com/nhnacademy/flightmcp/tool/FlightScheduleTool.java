package com.nhnacademy.flightmcp.tool;

import com.nhnacademy.flightmcp.client.FlyClient;
import com.nhnacademy.flightmcp.client.dto.FlyScheduleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FlightScheduleTool {

    private final FlyClient flyClient;

    @Tool(description = "출발 공항 아이디, 도착 공항 아이디, 날짜로 국내 항공편 스케줄을 검색합니다. 공항 아이디는 airportId 값을 그대로 사용하세요.")
    public List<FlyScheduleDto> searchFlightSchedule(
            @ToolParam(description = "출발 공항 아이디. airportId 값 사용 (예: NAARKJJ=광주, NAARKPC=제주)") String depAirportId,
            @ToolParam(description = "도착 공항 아이디. airportId 값 사용 (예: NAARKJJ=광주, NAARKPC=제주)") String arrAirportId,
            @ToolParam(description = "출발 날짜 yyyyMMdd 형식 (예: 20260626)") String depPlandTime
    ) {
        return flyClient.getFlyScheduleList(depAirportId, arrAirportId, depPlandTime);
    }
}
