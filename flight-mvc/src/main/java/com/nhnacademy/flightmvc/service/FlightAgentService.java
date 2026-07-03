package com.nhnacademy.flightmvc.service;

import com.nhnacademy.flightmvc.client.dto.FlyScheduleDto;
import com.nhnacademy.flightmvc.common.AirportConstants;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * MCP 툴을 장착한 LLM이 자율적으로 항공편을 검색하는 A2A 서비스.
 *
 * <p>사용자 자연어를 LLM에 전달하면, LLM이 {@code search_flight_schedule} MCP 툴을
 * 스스로 호출하고 결과를 {@link FlyScheduleDto} 리스트로 반환한다.
 * provider에 따라 Gemini 또는 Ollama 중 하나를 선택한다.
 */
@Service
public class FlightAgentService {


    private final Map<String, ChatClient> clientMap;

    public FlightAgentService(@Qualifier("agentChatClient") ChatClient geminiClient,
                              @Qualifier("agentOllamaChatClient") ChatClient ollamaClient) {
        this.clientMap = Map.of("gemini", geminiClient, "ollama", ollamaClient);
    }

    /**
     * 자연어 메시지를 받아 LLM이 MCP 툴을 호출한 뒤 항공편 목록을 반환한다.
     *
     * @param userMessage 사용자 입력 (예: "내일 김포에서 제주 가는 항공편 알려줘")
     * @param provider    사용할 모델 ("gemini" 또는 "ollama", null이면 gemini)
     * @return 항공편 목록
     */
    public List<FlyScheduleDto> chat(String userMessage, String provider) {
        // "내일", "모레" 같은 상대 날짜를 AI가 계산할 수 있도록 오늘 날짜를 yyyyMMdd로 준비
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        // provider가 null이거나 맵에 없는 값이면 기본값 "gemini" 사용
        ChatClient client = clientMap.getOrDefault(
                provider == null ? "gemini" : provider.toLowerCase(), clientMap.get("gemini"));

        return client.prompt()
                // 시스템 프롬프트: AI에게 역할 + "언제 MCP 툴(search_flight_schedule)을 호출할지"까지 절차로 지시
                .system("""
                        당신은 국내 항공편 검색 도우미입니다.
                        오늘 날짜는 %s입니다.

                        공항 코드 목록: %s

                        반드시 다음 순서로 처리하세요:
                        1. 위 공항 코드 목록에서 출발/도착 airportId를 찾는다.
                        2. 정확히 일치하는 airportId로 search_flight_schedule을 호출한다.
                        3. 툴 호출 결과를 설명 없이 JSON 배열로만 반환한다.
                        """.formatted(today, AirportConstants.AIRPORT_CODE_TEXT))
                // 사용자가 입력한 자연어 문장 그대로 전달
                .user(userMessage)
                // 실제 AI 호출. client는 agentChatClient라서 MCP 툴이 바인딩되어 있어
                // 필요하면 AI가 스스로 search_flight_schedule 툴을 호출해 데이터를 받아옴
                .call()
                // AI 최종 응답(JSON 배열)을 List<FlyScheduleDto>로 파싱
                // List<T> 같은 제네릭 타입은 .class로 못 쓰므로 ParameterizedTypeReference 사용
                .entity(new ParameterizedTypeReference<List<FlyScheduleDto>>() {});
    }
}
