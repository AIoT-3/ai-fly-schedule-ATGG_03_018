package com.nhnacademy.flightmvc.controller;

import com.nhnacademy.flightmvc.client.dto.AirLineDto;
import com.nhnacademy.flightmvc.client.dto.AirPortDto;
import com.nhnacademy.flightmvc.client.dto.FlyScheduleDto;
import com.nhnacademy.flightmvc.service.McpFlightService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(McpRestController.class)
class McpRestControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean McpFlightService mcpFlightService;

    private final FlyScheduleDto flight = new FlyScheduleDto(
            "아시아나항공", "제주", "202606271355", "광주", "202606271300", "49800", "0", "OZ8143");

    private final AirPortDto airport = new AirPortDto("NAARKJJ", "광주");
    private final AirLineDto airline = new AirLineDto("OZ", "아시아나항공");

    @BeforeEach
    void setUp() {
        when(mcpFlightService.searchFlights(any(), any(), any())).thenReturn(List.of(flight));
        when(mcpFlightService.searchFlightsByTime(any(), any(), any(), any())).thenReturn(List.of(flight));
        when(mcpFlightService.searchFlightsByPrice(any(), any(), any(), any(), any())).thenReturn(List.of(flight));
        when(mcpFlightService.getAirportList()).thenReturn(List.of(airport));
        when(mcpFlightService.getAirlineList()).thenReturn(List.of(airline));
        when(mcpFlightService.findAirportByName(any())).thenReturn(airport);
        when(mcpFlightService.findAirlineByName(any())).thenReturn(airline);
    }

    // ── /api/mcp/flights/search ───────────────────────────────────────────────

    @Test
    void searchFlights_returnsGroupedByAirline() throws Exception {
        mockMvc.perform(get("/api/mcp/flights/search")
                        .param("departure", "광주")
                        .param("arrival", "제주")
                        .param("date", "20260627"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.아시아나항공").isArray())
                .andExpect(jsonPath("$.아시아나항공[0].vihicleId").value("OZ8143"));
    }

    @Test
    void searchFlights_missingParam_returns400() throws Exception {
        mockMvc.perform(get("/api/mcp/flights/search")
                        .param("departure", "광주")
                        .param("arrival", "제주"))
                .andExpect(status().isBadRequest());
    }

    // ── /api/mcp/flights/search/time ─────────────────────────────────────────

    @Test
    void searchFlightsByTime_withAfterTime_returnsFiltered() throws Exception {
        mockMvc.perform(get("/api/mcp/flights/search/time")
                        .param("departure", "광주")
                        .param("arrival", "제주")
                        .param("date", "20260627")
                        .param("afterTime", "1200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.아시아나항공").isArray());
    }

    @Test
    void searchFlightsByTime_withoutAfterTime_returnsAll() throws Exception {
        mockMvc.perform(get("/api/mcp/flights/search/time")
                        .param("departure", "광주")
                        .param("arrival", "제주")
                        .param("date", "20260627"))
                .andExpect(status().isOk());
    }

    // ── /api/mcp/flights/search/price ────────────────────────────────────────

    @Test
    void searchFlightsByPrice_withMinMax_returnsFiltered() throws Exception {
        mockMvc.perform(get("/api/mcp/flights/search/price")
                        .param("departure", "광주")
                        .param("arrival", "제주")
                        .param("date", "20260627")
                        .param("minPrice", "40000")
                        .param("maxPrice", "60000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.아시아나항공[0].economyCharge").value("49800"));
    }

    @Test
    void searchFlightsByPrice_withoutPriceBounds_returnsAll() throws Exception {
        mockMvc.perform(get("/api/mcp/flights/search/price")
                        .param("departure", "광주")
                        .param("arrival", "제주")
                        .param("date", "20260627"))
                .andExpect(status().isOk());
    }

    // ── /api/mcp/airports ────────────────────────────────────────────────────

    @Test
    void getAirports_returnsAirportList() throws Exception {
        mockMvc.perform(get("/api/mcp/airports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].airportId").value("NAARKJJ"))
                .andExpect(jsonPath("$[0].airportName").value("광주"));
    }

    @Test
    void getAirportCode_returnsMatchingAirport() throws Exception {
        mockMvc.perform(get("/api/mcp/airports/code")
                        .param("airportName", "광주"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.airportId").value("NAARKJJ"));
    }

    // ── /api/mcp/airlines ────────────────────────────────────────────────────

    @Test
    void getAirlines_returnsAirlineList() throws Exception {
        mockMvc.perform(get("/api/mcp/airlines"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].airlineId").value("OZ"))
                .andExpect(jsonPath("$[0].airlineName").value("아시아나항공"));
    }

    @Test
    void getAirlineId_returnsMatchingAirline() throws Exception {
        mockMvc.perform(get("/api/mcp/airlines/id")
                        .param("airlineName", "아시아나항공"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.airlineId").value("OZ"));
    }

    // ── 빈 결과 ───────────────────────────────────────────────────────────────

    @Test
    void searchFlights_emptyResult_returnsEmptyObject() throws Exception {
        when(mcpFlightService.searchFlights(any(), any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/api/mcp/flights/search")
                        .param("departure", "광주")
                        .param("arrival", "제주")
                        .param("date", "20260627"))
                .andExpect(status().isOk())
                .andExpect(content().string("{}"));
    }
}
