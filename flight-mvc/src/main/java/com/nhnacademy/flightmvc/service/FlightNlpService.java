package com.nhnacademy.flightmvc.service;

import com.nhnacademy.flightmvc.client.dto.FlightQueryDto;
import com.nhnacademy.flightmvc.common.AirportConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 자연어에서 항공편 검색 파라미터(출발·도착 공항 코드, 날짜)를 추출하는 NLP 서비스.
 *
 * <p>{@link AirportConstants}의 공항 코드 목록과 오늘 날짜를 프롬프트에 포함하여 LLM에 전달하고,
 * 응답을 {@link FlightQueryDto}로 파싱해 반환한다. HTTP 호출 없이 상수 기반으로 동작한다.
 */
@Slf4j
@Service
public class FlightNlpService {

    private final ChatClient geminiClient;
    private final ChatClient ollamaClient;

    public FlightNlpService(@Qualifier("chatClient") ChatClient geminiClient,
                            @Qualifier("ollamaChatClient") ChatClient ollamaClient) {
        this.geminiClient = geminiClient;
        this.ollamaClient = ollamaClient;
    }

    /**
     * 자연어 입력에서 출발 공항, 도착 공항, 날짜를 추출한다.
     *
     * @param userMessage 사용자 입력 (예: "내일 광주에서 제주로 가는 항공편")
     * @param provider    사용할 모델 ("gemini" 또는 "ollama")
     * @return LLM이 추출한 {@link FlightQueryDto}
     */
    public FlightQueryDto extractFlightQuery(String userMessage, String provider) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        String prompt = """
                오늘 날짜: %s
                공항 코드 목록: %s

                사용자 입력: "%s"

                위 입력에서 다음을 추출하세요:
                - depAirportId: 출발 공항 코드 (위 목록에서 선택)
                - arrAirportId: 도착 공항 코드 (위 목록에서 선택)
                - depPlandTime: 출발 날짜 yyyyMMdd 형식 ("내일"=오늘+1일, "모레"=오늘+2일)
                """.formatted(today, AirportConstants.AIRPORT_CODE_TEXT, userMessage);

        ChatClient client = "ollama".equalsIgnoreCase(provider) ? ollamaClient : geminiClient;
        FlightQueryDto result = client.prompt()
                .user(prompt)
                .call()
                .entity(FlightQueryDto.class);

        log.info("NLP 추출 결과: {}", result);
        return result;
    }
}