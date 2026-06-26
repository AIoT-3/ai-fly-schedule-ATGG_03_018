package com.nhnacademy.flightmcp;

import com.nhnacademy.flightmcp.client.dto.FlyScheduleDto;
import com.nhnacademy.flightmcp.tool.FlightScheduleTool;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
@SpringBootTest
class FlightScheduleToolTest {

    @Autowired
    FlightScheduleTool flightScheduleTool;

    @Test
    @DisplayName("광주 → 제주 내일 항공편 검색")
    void searchGwangjuToJeju() {
        String tomorrow = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        List<FlyScheduleDto> result = flightScheduleTool.searchFlightSchedule(
                "NAARKJJ",  // 광주
                "NAARKPC",  // 제주
                tomorrow
        );

        log.info("검색 결과 {}건", result.size());
        result.forEach(f -> log.info("  {} | {} → {} | {} → {} | 일반 {}원",
                f.vihicleId(), f.depAirportName(), f.arrAirportName(),
                f.depPlandTime(), f.arrPlandTime(), f.economyCharge()));

        assertThat(result).isNotEmpty();
    }

    @Test
    @DisplayName("김포 → 제주 오늘 항공편 검색")
    void searchGimpToJeju() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        List<FlyScheduleDto> result = flightScheduleTool.searchFlightSchedule(
                "NAARKSS",  // 김포
                "NAARKPC",  // 제주
                today
        );

        log.info("김포→제주 검색 결과 {}건", result.size());
        result.forEach(f -> log.info("  {} | {} → {} | {}원",
                f.vihicleId(), f.depPlandTime(), f.arrPlandTime(), f.economyCharge()));

        assertThat(result).isNotNull();
    }
}