package com.nhnacademy.flightmcp.client.dto;

import org.springframework.context.annotation.Description;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 항공편 스케줄 DTO.
 *
 * <p>공공 항공 API({@code /getFlightScheduleList}) 응답에서 파싱되며,
 * {@link com.nhnacademy.flightmcp.tool.FlightScheduleTool}을 통해 LLM에 반환된다.
 * 시간 필드({@code depPlandTime}, {@code arrPlandTime})는 {@code yyyyMMddHHmm} 형식 문자열이다.
 *
 * @param airlineName    항공사명 (예: 아시아나항공)
 * @param arrAirportName 도착 공항명 (예: 제주)
 * @param arrPlandTime   도착 예정 시간 {@code yyyyMMddHHmm} (예: {@code 202606201355})
 * @param depAirportName 출발 공항명 (예: 광주)
 * @param depPlandTime   출발 예정 시간 {@code yyyyMMddHHmm} (예: {@code 202606201300})
 * @param economyCharge  이코노미석 요금 (원, 예: {@code 49800})
 * @param prestigeCharge 프리미엄석 요금 (원, {@code 0}이면 미운영)
 * @param vihicleId      편명 (예: OZ8143)
 */
public record FlyScheduleDto(
        @Description("항공사명") String airlineName,
        @Description("도착 공항명") String arrAirportName,
        @Description("도착 예정 시간") String arrPlandTime,
        @Description("출발 공항명") String depAirportName,
        @Description("출발 예정 시간") String depPlandTime,
        @Description("이코노미석 요금") String economyCharge,
        @Description("프리미엄석 요금") String prestigeCharge,
        @Description("비행기 번호") String vihicleId
) {
    public LocalDateTime convertArrPlandTime() {
        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmm");
        try {
            Date date = dateFormat.parse(arrPlandTime);
            return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    public LocalDateTime convertDepPlandTime() {
        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmm");
        try {
            Date date = dateFormat.parse(depPlandTime);
            return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }
}
