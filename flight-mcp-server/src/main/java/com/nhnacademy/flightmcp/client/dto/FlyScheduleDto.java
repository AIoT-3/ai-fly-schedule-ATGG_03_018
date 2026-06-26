package com.nhnacademy.flightmcp.client.dto;

import org.springframework.context.annotation.Description;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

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
