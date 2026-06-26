package com.nhnacademy.flightmvc.common;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * 국내 공항 한글명↔코드 매핑 상수 모음.
 *
 * <p>{@link com.nhnacademy.flightmvc.service.FlightAgentService}가 AI 시스템 프롬프트에
 * {@link #AIRPORT_CODE_TEXT}를 주입하여 LLM이 공항 코드를 정확히 사용하도록 유도한다.
 */
public class AirportConstants {

    /**
     * 한글 공항명 → 공항 코드 맵 (예: {@code "김포" → "NAARKSS"}).
     */
    public static final Map<String, String> AIRPORT_MAP = Map.ofEntries(
            Map.entry("무안", "NAARKJB"),
            Map.entry("광주", "NAARKJJ"),
            Map.entry("군산", "NAARKJK"),
            Map.entry("여수", "NAARKJY"),
            Map.entry("원주", "NAARKNW"),
            Map.entry("양양", "NAARKNY"),
            Map.entry("제주", "NAARKPC"),
            Map.entry("김해", "NAARKPK"),
            Map.entry("부산", "NAARKPK"),
            Map.entry("사천", "NAARKPS"),
            Map.entry("울산", "NAARKPU"),
            Map.entry("인천", "NAARKSI"),
            Map.entry("김포", "NAARKSS"),
            Map.entry("포항", "NAARKTH"),
            Map.entry("대구", "NAARKTN"),
            Map.entry("청주", "NAARKTU")
    );

    /**
     * AI 프롬프트에 삽입하는 공항 코드 텍스트 (예: {@code "김포=NAARKSS, 제주=NAARKPC, ..."}).
     */
    public static final String AIRPORT_CODE_TEXT = AIRPORT_MAP.entrySet().stream()
            .map(e -> e.getKey() + "=" + e.getValue())
            .collect(Collectors.joining(", "));

    private AirportConstants() {}
}