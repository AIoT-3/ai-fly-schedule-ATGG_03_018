package com.nhnacademy.flightmvc.service;

import com.nhnacademy.flightmvc.client.McpServerClient;
import com.nhnacademy.flightmvc.client.dto.AirLineDto;
import com.nhnacademy.flightmvc.client.dto.AirPortDto;
import com.nhnacademy.flightmvc.client.dto.FlyScheduleDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class McpFlightServiceTest {

    @Mock McpServerClient mcpServerClient;
    @InjectMocks McpFlightService mcpFlightService;

    private final List<AirPortDto> airports = List.of(
            new AirPortDto("NAARKJJ", "광주"),
            new AirPortDto("NAARKPC", "제주"),
            new AirPortDto("NAARKSS", "김포")
    );

    private final List<AirLineDto> airlines = List.of(
            new AirLineDto("OZ", "아시아나항공"),
            new AirLineDto("KE", "대한항공")
    );

    // depPlandTime 마지막 4자리: 1300, 1400
    private final FlyScheduleDto flight1 = new FlyScheduleDto(
            "아시아나항공", "제주", "202606271355", "광주", "202606271300", "49800", "0", "OZ8143");
    private final FlyScheduleDto flight2 = new FlyScheduleDto(
            "대한항공", "제주", "202606271500", "광주", "202606271400", "55000", "0", "KE1234");

    @BeforeEach
    void setUp() {
        when(mcpServerClient.getAirportList()).thenReturn(airports);
        when(mcpServerClient.getFlightList(any(), any(), any()))
                .thenReturn(List.of(flight1, flight2));
    }

    // ── getAirportList / getAirlineList ───────────────────────────────────────

    @Test
    void getAirportList_delegatesToClient() {
        assertThat(mcpFlightService.getAirportList()).isEqualTo(airports);
        verify(mcpServerClient).getAirportList();
    }

    @Test
    void getAirlineList_delegatesToClient() {
        when(mcpServerClient.getAirlineList()).thenReturn(airlines);
        assertThat(mcpFlightService.getAirlineList()).isEqualTo(airlines);
        verify(mcpServerClient).getAirlineList();
    }

    // ── searchFlights: 공항 이름 → 코드 변환 ─────────────────────────────────

    @Test
    @DisplayName("공항명으로 검색하면 코드로 변환되어 client에 전달된다")
    void searchFlights_byAirportName_resolvesToCode() {
        mcpFlightService.searchFlights("광주", "제주", "20260627");

        verify(mcpServerClient).getFlightList("NAARKJJ", "NAARKPC", "20260627");
    }

    @Test
    @DisplayName("공항 코드를 직접 입력하면 그대로 client에 전달된다")
    void searchFlights_byAirportCode_passedThrough() {
        mcpFlightService.searchFlights("NAARKSS", "NAARKPC", "20260627");

        verify(mcpServerClient).getFlightList("NAARKSS", "NAARKPC", "20260627");
    }

    @Test
    @DisplayName("알 수 없는 공항명은 입력값 그대로 전달된다")
    void searchFlights_unknownAirport_passesInputAsIs() {
        mcpFlightService.searchFlights("신공항", "제주", "20260627");

        verify(mcpServerClient).getFlightList("신공항", "NAARKPC", "20260627");
    }

    // ── searchFlights: 날짜 파싱 ─────────────────────────────────────────────

    @Test
    @DisplayName("'오늘'은 오늘 날짜 yyyyMMdd로 변환된다")
    void searchFlights_오늘_parsedToToday() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        mcpFlightService.searchFlights("광주", "제주", "오늘");

        ArgumentCaptor<String> dateCaptor = ArgumentCaptor.forClass(String.class);
        verify(mcpServerClient).getFlightList(any(), any(), dateCaptor.capture());
        assertThat(dateCaptor.getValue()).isEqualTo(today);
    }

    @Test
    @DisplayName("'내일'은 내일 날짜 yyyyMMdd로 변환된다")
    void searchFlights_내일_parsedToTomorrow() {
        String tomorrow = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        mcpFlightService.searchFlights("광주", "제주", "내일");

        ArgumentCaptor<String> dateCaptor = ArgumentCaptor.forClass(String.class);
        verify(mcpServerClient).getFlightList(any(), any(), dateCaptor.capture());
        assertThat(dateCaptor.getValue()).isEqualTo(tomorrow);
    }

    @Test
    @DisplayName("'모레'는 모레 날짜 yyyyMMdd로 변환된다")
    void searchFlights_모레_parsedToDayAfterTomorrow() {
        String dayAfter = LocalDate.now().plusDays(2).format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        mcpFlightService.searchFlights("광주", "제주", "모레");

        ArgumentCaptor<String> dateCaptor = ArgumentCaptor.forClass(String.class);
        verify(mcpServerClient).getFlightList(any(), any(), dateCaptor.capture());
        assertThat(dateCaptor.getValue()).isEqualTo(dayAfter);
    }

    @Test
    @DisplayName("'2026-06-27' 같이 구분자가 있는 날짜는 숫자만 추출한다")
    void searchFlights_dashedDate_extractsDigits() {
        mcpFlightService.searchFlights("광주", "제주", "2026-06-27");

        verify(mcpServerClient).getFlightList(any(), any(), eq("20260627"));
    }

    @Test
    @DisplayName("한글 날짜 '2026년6월27일'은 숫자만 이어붙여 전달한다")
    void searchFlights_koreanDate_extractsOnlyDigits() {
        mcpFlightService.searchFlights("광주", "제주", "2026년6월27일");

        ArgumentCaptor<String> dateCaptor = ArgumentCaptor.forClass(String.class);
        verify(mcpServerClient).getFlightList(any(), any(), dateCaptor.capture());
        // '년','월','일' 제거 후 숫자만 남음 (2026 + 6 + 27 = "2026627")
        assertThat(dateCaptor.getValue()).matches("\\d+").contains("2026").contains("27");
    }

    // ── searchFlightsByIds ────────────────────────────────────────────────────

    @Test
    @DisplayName("searchFlightsByIds는 변환 없이 코드를 그대로 전달한다")
    void searchFlightsByIds_delegatesDirectly() {
        mcpFlightService.searchFlightsByIds("NAARKJJ", "NAARKPC", "20260627");

        verify(mcpServerClient).getFlightList("NAARKJJ", "NAARKPC", "20260627");
    }

    // ── searchFlightsByTime ───────────────────────────────────────────────────

    @Test
    @DisplayName("afterTime 이후 출발편만 반환한다")
    void searchFlightsByTime_filtersFlightsAfterGivenTime() {
        List<FlyScheduleDto> result = mcpFlightService.searchFlightsByTime("광주", "제주", "20260627", "1330");

        // flight1: 1300 < 1330 → 제외, flight2: 1400 >= 1330 → 포함
        assertThat(result).containsExactly(flight2);
    }

    @Test
    @DisplayName("HH:mm 형식의 afterTime도 처리한다")
    void searchFlightsByTime_colonFormatAfterTime() {
        List<FlyScheduleDto> result = mcpFlightService.searchFlightsByTime("광주", "제주", "20260627", "13:30");

        assertThat(result).containsExactly(flight2);
    }

    @Test
    @DisplayName("afterTime이 null이면 전체 반환한다")
    void searchFlightsByTime_nullAfterTime_returnsAll() {
        List<FlyScheduleDto> result = mcpFlightService.searchFlightsByTime("광주", "제주", "20260627", null);

        assertThat(result).containsExactlyInAnyOrder(flight1, flight2);
    }

    @Test
    @DisplayName("afterTime이 빈 문자열이면 전체 반환한다")
    void searchFlightsByTime_blankAfterTime_returnsAll() {
        List<FlyScheduleDto> result = mcpFlightService.searchFlightsByTime("광주", "제주", "20260627", "  ");

        assertThat(result).containsExactlyInAnyOrder(flight1, flight2);
    }

    @Test
    @DisplayName("모든 항공편이 afterTime 이전이면 빈 리스트를 반환한다")
    void searchFlightsByTime_allBeforeTime_returnsEmpty() {
        List<FlyScheduleDto> result = mcpFlightService.searchFlightsByTime("광주", "제주", "20260627", "1500");

        assertThat(result).isEmpty();
    }

    // ── searchFlightsByPrice ──────────────────────────────────────────────────

    @Test
    @DisplayName("최소 요금 이상의 항공편만 반환한다")
    void searchFlightsByPrice_onlyMin_filtersLower() {
        // flight1: 49800, flight2: 55000
        List<FlyScheduleDto> result = mcpFlightService.searchFlightsByPrice("광주", "제주", "20260627", 50000, null);

        assertThat(result).containsExactly(flight2);
    }

    @Test
    @DisplayName("최대 요금 이하의 항공편만 반환한다")
    void searchFlightsByPrice_onlyMax_filtersHigher() {
        List<FlyScheduleDto> result = mcpFlightService.searchFlightsByPrice("광주", "제주", "20260627", null, 50000);

        assertThat(result).containsExactly(flight1);
    }

    @Test
    @DisplayName("min/max 범위 내 항공편만 반환한다")
    void searchFlightsByPrice_withRange_filtersBoth() {
        List<FlyScheduleDto> result = mcpFlightService.searchFlightsByPrice("광주", "제주", "20260627", 40000, 52000);

        assertThat(result).containsExactly(flight1);
    }

    @Test
    @DisplayName("min/max가 모두 null이면 전체 반환한다")
    void searchFlightsByPrice_nullBounds_returnsAll() {
        List<FlyScheduleDto> result = mcpFlightService.searchFlightsByPrice("광주", "제주", "20260627", null, null);

        assertThat(result).containsExactlyInAnyOrder(flight1, flight2);
    }

    // ── findAirportByName / findAirlineByName ─────────────────────────────────

    @Test
    @DisplayName("이름으로 공항을 조회한다 (부분 일치)")
    void findAirportByName_found() {
        AirPortDto result = mcpFlightService.findAirportByName("광주");
        assertThat(result).isNotNull();
        assertThat(result.airportId()).isEqualTo("NAARKJJ");
    }

    @Test
    @DisplayName("일치하는 공항이 없으면 null을 반환한다")
    void findAirportByName_notFound_returnsNull() {
        AirPortDto result = mcpFlightService.findAirportByName("존재하지않는공항");
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("이름으로 항공사를 조회한다")
    void findAirlineByName_found() {
        when(mcpServerClient.getAirlineList()).thenReturn(airlines);
        AirLineDto result = mcpFlightService.findAirlineByName("아시아나");
        assertThat(result).isNotNull();
        assertThat(result.airlineId()).isEqualTo("OZ");
    }

    @Test
    @DisplayName("일치하는 항공사가 없으면 null을 반환한다")
    void findAirlineByName_notFound_returnsNull() {
        when(mcpServerClient.getAirlineList()).thenReturn(airlines);
        AirLineDto result = mcpFlightService.findAirlineByName("없는항공");
        assertThat(result).isNull();
    }
}
