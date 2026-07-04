package com.nhnacademy.flightmcp.client;

import com.nhnacademy.flightmcp.client.dto.AirLineDto;
import com.nhnacademy.flightmcp.client.dto.AirPortDto;
import com.nhnacademy.flightmcp.client.dto.FlyScheduleDto;
import com.nhnacademy.flightmcp.properties.FlyProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * 공공데이터포털 항공 API HTTP 클라이언트.
 *
 * <p>{@link FlyProperties}에서 URL과 서비스 키를 읽어 REST 요청을 보내고,
 * JSON 응답을 파싱하여 DTO 리스트로 변환한다.
 * {@link com.nhnacademy.flightmcp.tool} 패키지의 MCP 툴들이 이 클래스를 통해 데이터를 조회한다.
 *
 * <pre>
 * [flow]
 * MCP 툴 (AirlineListTool / AirportListTool / FlightScheduleTool)
 *   └─ FlyClient           ← 여기
 *        └─ 공공데이터포털 항공 API (HTTP GET)
 * </pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FlyClient {

    private final FlyProperties flyProperties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    /**
     * 운항 중인 항공사 목록을 조회한다.
     *
     * <p>응답 JSON의 {@code response.body.items.item} 배열을 {@link AirLineDto} 리스트로 변환한다.
     * 파싱 오류 발생 시 빈 리스트를 반환한다.
     *
     * @return 항공사 ID·이름 목록
     */
    public List<AirLineDto> getAirLineList() {
        List<AirLineDto> airLineDtoList = new ArrayList<>();

        RestClient.ResponseSpec responseSpec = restClient
                .get()
                .uri(flyProperties.getAirlineUrl(), u -> u
                        .queryParam("serviceKey", flyProperties.getServiceKey())
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve();

        String body = responseSpec.body(String.class);
        log.info("airline body: {}", body);

        try {
            JsonNode jsonNode = objectMapper.readValue(body, JsonNode.class);
            JsonNode itemList = jsonNode.get("response").get("body").get("items").get("item");

            for (int i = 0; i < itemList.size(); i++) {
                String airlineId = itemList.get(i).get("airlineId").asText();
                String airlineName = itemList.get(i).get("airlineNm").asText();
                airLineDtoList.add(new AirLineDto(airlineId, airlineName));
            }
        } catch (Exception e) {
            log.error("getAirLineList error: {}", e.getMessage(), e);
        }

        return airLineDtoList;
    }

    /**
     * 사용 가능한 공항 목록을 조회한다.
     *
     * <p>응답 JSON의 {@code response.body.items.item} 배열을 {@link AirPortDto} 리스트로 변환한다.
     * 파싱 오류 발생 시 {@link RuntimeException}을 던진다.
     *
     * @return 공항 코드·이름 목록
     */
    public List<AirPortDto> getAirportList() {
        RestClient.ResponseSpec responseSpec = restClient
                .get()
                .uri(flyProperties.getAirportUrl(), u -> u
                        .queryParam("serviceKey", flyProperties.getServiceKey())
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve();

        String result = responseSpec.body(String.class);
        log.info("airport body: {}", result);
        List<AirPortDto> airPortList = new ArrayList<>();

        try {
            JsonNode node = objectMapper.readValue(result, JsonNode.class);
            JsonNode itemNode = node.get("response").get("body").get("items").get("item");

            for (int i = 0; i < itemNode.size(); i++) {
                JsonNode v = itemNode.get(i);
                airPortList.add(new AirPortDto(v.get("airportId").asText(), v.get("airportNm").asText()));
            }
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }

        return airPortList;
    }

    /**
     * 출발/도착 공항 코드와 날짜로 항공편 스케줄을 조회한다.
     *
     * <p>응답 JSON의 {@code response.body.items.item} 배열을 {@link FlyScheduleDto} 리스트로 변환한다.
     * 파싱 오류 발생 시 로그를 남기고 {@link RuntimeException}을 던진다.
     *
     * @param depAirportId  출발 공항 코드 (예: {@code NAARKJJ})
     * @param arrAirportId  도착 공항 코드 (예: {@code NAARKPC})
     * @param depPlandTime  출발 날짜 {@code yyyyMMdd} 형식 (예: {@code 20260627})
     * @return 항공편 스케줄 목록
     */
    public List<FlyScheduleDto> getFlyScheduleList(String depAirportId, String arrAirportId, String depPlandTime) {
        RestClient.ResponseSpec responseSpec = restClient
                .get()
                .uri(flyProperties.getScheduleUrl(), u -> u
                        .queryParam("serviceKey", flyProperties.getServiceKey())
                        .queryParam("depAirportId", depAirportId)
                        .queryParam("arrAirportId", arrAirportId)
                        .queryParam("depPlandTime", depPlandTime)
                        .queryParam("numOfRows", "10")
                        .queryParam("pageNo", "1")
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve();

        String result = responseSpec.body(String.class);
        log.info("schedule body: {}", result);
        List<FlyScheduleDto> flyScheduleDtoList = new ArrayList<>();

        try {
            JsonNode node = objectMapper.readValue(result, JsonNode.class);
            JsonNode itemNode = node.get("response").get("body").get("items").get("item");

            for (int i = 0; i < itemNode.size(); i++) {
                JsonNode v = itemNode.get(i);
                flyScheduleDtoList.add(new FlyScheduleDto(
                        v.get("airlineNm").asString(),
                        v.get("arrAirportNm").asText(),
                        v.get("arrPlandTime").asText(),
                        v.get("depAirportNm").asText(),
                        v.get("depPlandTime").asText(),
                        v.get("economyCharge").asText(),
                        v.get("prestigeCharge").asText(),
                        v.get("vihicleId").asText()
                ));
            }
        } catch (Throwable e) {
            log.error("getFlyScheduleList error: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }

        log.info("flyScheduleDtoList size: {}", flyScheduleDtoList.size());
        return flyScheduleDtoList;
    }
}
