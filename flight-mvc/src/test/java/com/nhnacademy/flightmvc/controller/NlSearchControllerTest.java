package com.nhnacademy.flightmvc.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhnacademy.flightmvc.client.dto.FlightQueryDto;
import com.nhnacademy.flightmvc.client.dto.FlyScheduleDto;
import com.nhnacademy.flightmvc.service.FlightAgentService;
import com.nhnacademy.flightmvc.service.FlightNlpService;
import com.nhnacademy.flightmvc.service.McpFlightService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NlSearchController.class)
class NlSearchControllerTest {

    @Autowired MockMvc mockMvc;
    ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean FlightNlpService flightNlpService;
    @MockitoBean McpFlightService mcpFlightService;
    @MockitoBean FlightAgentService flightAgentService;

    private final FlightQueryDto query = new FlightQueryDto("NAARKJJ", "NAARKPC", "20260627");

    private final FlyScheduleDto flight = new FlyScheduleDto(
            "아시아나항공", "제주", "202606271355", "광주", "202606271300", "49800", "0", "OZ8143");

    @BeforeEach
    void setUp() {
        when(flightNlpService.extractFlightQuery(any(), any())).thenReturn(query);
        when(mcpFlightService.searchFlightsByIds(any(), any(), any())).thenReturn(List.of(flight));
        when(flightAgentService.chat(any(), any())).thenReturn(List.of(flight));
    }

    // ── POST /api/nl-search/search (Coordinator) ─────────────────────────────

    @Test
    void searchByCoordinator_returnsSuccessWithExtractedParams() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("message", "내일 광주에서 제주로", "model", "gemini"));

        mockMvc.perform(post("/api/nl-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.extractedParams.depAirportId").value("NAARKJJ"))
                .andExpect(jsonPath("$.extractedParams.arrAirportId").value("NAARKPC"))
                .andExpect(jsonPath("$.extractedParams.depPlandTime").value("20260627"));
    }

    @Test
    void searchByCoordinator_returnsFlightsGroupedByAirline() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("message", "내일 광주에서 제주로", "model", "gemini"));

        mockMvc.perform(post("/api/nl-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.아시아나항공").isArray())
                .andExpect(jsonPath("$.data.아시아나항공[0].vihicleId").value("OZ8143"))
                .andExpect(jsonPath("$.data.아시아나항공[0].economyCharge").value("49800"));
    }

    @Test
    void searchByCoordinator_emptyFlights_returnsEmptyData() throws Exception {
        when(mcpFlightService.searchFlightsByIds(any(), any(), any())).thenReturn(List.of());

        String body = objectMapper.writeValueAsString(Map.of("message", "없는 노선 검색", "model", "gemini"));

        mockMvc.perform(post("/api/nl-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void searchByCoordinator_modelOllama_callsServiceWithOllama() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("message", "내일 광주에서 제주로", "model", "ollama"));

        mockMvc.perform(post("/api/nl-search/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    // ── POST /api/nl-search/search/a2a (A2A) ─────────────────────────────────

    @Test
    void searchByA2A_returnsSuccessWithGroupedFlights() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("message", "내일 광주에서 제주로", "model", "gemini"));

        mockMvc.perform(post("/api/nl-search/search/a2a")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.아시아나항공").isArray())
                .andExpect(jsonPath("$.data.아시아나항공[0].vihicleId").value("OZ8143"));
    }

    @Test
    void searchByA2A_emptyResult_returnsEmptyData() throws Exception {
        when(flightAgentService.chat(any(), any())).thenReturn(List.of());

        String body = objectMapper.writeValueAsString(Map.of("message", "없는 노선", "model", "gemini"));

        mockMvc.perform(post("/api/nl-search/search/a2a")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void searchByA2A_multipleAirlines_groupedCorrectly() throws Exception {
        FlyScheduleDto flight2 = new FlyScheduleDto(
                "대한항공", "제주", "202606271500", "광주", "202606271400", "55000", "0", "KE1234");
        when(flightAgentService.chat(any(), any())).thenReturn(List.of(flight, flight2));

        String body = objectMapper.writeValueAsString(Map.of("message", "내일 광주에서 제주로", "model", "gemini"));

        mockMvc.perform(post("/api/nl-search/search/a2a")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.아시아나항공").isArray())
                .andExpect(jsonPath("$.data.대한항공").isArray());
    }

    @Test
    void searchByCoordinator_missingBody_returns400() throws Exception {
        mockMvc.perform(post("/api/nl-search/search")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
