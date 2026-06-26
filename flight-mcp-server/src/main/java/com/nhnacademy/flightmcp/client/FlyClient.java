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

@Slf4j
@Component
@RequiredArgsConstructor
public class FlyClient {

    private final FlyProperties flyProperties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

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

    public List<AirPortDto> getAirportList() {
        RestClient.ResponseSpec responseSpec = restClient
                .get()
                .uri(flyProperties.getAirportUrl(), u -> u
                        .queryParam("serviceKey", flyProperties.getServiceKey())
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve();

        String result = responseSpec.body(String.class);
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
        List<FlyScheduleDto> flyScheduleDtoList = new ArrayList<>();

        try {
            JsonNode node = objectMapper.readValue(result, JsonNode.class);
            JsonNode itemNode = node.get("response").get("body").get("items").get("item");

            for (int i = 0; i < itemNode.size(); i++) {
                JsonNode v = itemNode.get(i);
                flyScheduleDtoList.add(new FlyScheduleDto(
                        v.get("airlineNm").asText(),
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
