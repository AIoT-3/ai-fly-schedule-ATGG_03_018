package com.nhnacademy.flightmvc.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;

/**
 * {@link ChatClient} 빈 설정.
 *
 * <p>{@code app.ai.provider} 값({@code gemini} 또는 {@code ollama})에 따라
 * 사용할 LLM 모델을 런타임에 선택한다.
 *
 * <ul>
 *   <li>{@code chatClient} (Primary) — {@link com.nhnacademy.flightmvc.service.FlightNlpService}에서
 *       자연어 파라미터 추출용으로 사용. MCP 툴 없이 순수 텍스트 응답만 처리.</li>
 *   <li>{@code agentChatClient} — {@link com.nhnacademy.flightmvc.service.FlightAgentService}에서
 *       A2A 검색용으로 사용. MCP 툴 콜백과 {@link TokenUsageLoggingAdvisor}가 장착된다.</li>
 * </ul>
 */
@Configuration
public class ChatClientConfig {

    // Coordinator(FlightNlpService)용 순수 Gemini 클라이언트. MCP 툴 없음 → 텍스트 추출만 가능
    // 여러 ChatClient 빈이 있어 타입만으로는 주입 대상이 모호하므로 @Primary로 기본값 지정
    @Bean
    @Primary
    public ChatClient chatClient(GoogleGenAiChatModel gemini) {
        return ChatClient.builder(gemini).build();
    }

    // Coordinator용 순수 Ollama 클라이언트 (gemini 대신 로컬 모델을 쓰고 싶을 때 선택)
    @Bean("ollamaChatClient")
    public ChatClient ollamaChatClient(OllamaChatModel ollama) {
        return ChatClient.builder(ollama).build();
    }

    // A2A(FlightAgentService)용 Gemini 클라이언트: MCP 툴을 바인딩해서 AI가 스스로 툴콜 가능
    @Bean("agentChatClient")
    public ChatClient agentChatClient(GoogleGenAiChatModel gemini,
                                      // mcpToolProvider는 SSE로 MCP 서버(:9100)에 붙어야 만들어지므로
                                      // 앱 시작 시 서버가 안 떠있어도 기동되도록 지연 주입(@Lazy)
                                      @Lazy SyncMcpToolCallbackProvider mcpToolProvider) {
        return ChatClient.builder(gemini)
                // MCP 서버가 노출한 @Tool 3개(공항/항공사/스케줄 조회)를 AI가 호출 가능한 도구로 등록
                .defaultToolCallbacks(mcpToolProvider)
                // 토큰 사용량 로깅 + 요청/응답 로깅 어드바이저 장착
                .defaultAdvisors(new TokenUsageLoggingAdvisor(), new SimpleLoggerAdvisor())
                .build();
    }

    // A2A용 Ollama 클라이언트: agentChatClient와 동일한 구성이지만 로컬 모델 사용
    @Bean("agentOllamaChatClient")
    public ChatClient agentOllamaChatClient(OllamaChatModel ollama,
                                            @Lazy SyncMcpToolCallbackProvider mcpToolProvider) {
        return ChatClient.builder(ollama)
                .defaultToolCallbacks(mcpToolProvider)
                .defaultAdvisors(new TokenUsageLoggingAdvisor(), new SimpleLoggerAdvisor())
                .build();
    }
}