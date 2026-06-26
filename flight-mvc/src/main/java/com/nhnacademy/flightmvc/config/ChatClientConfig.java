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

    @Bean
    @Primary
    public ChatClient chatClient(GoogleGenAiChatModel gemini) {
        return ChatClient.builder(gemini).build();
    }

    @Bean("ollamaChatClient")
    public ChatClient ollamaChatClient(OllamaChatModel ollama) {
        return ChatClient.builder(ollama).build();
    }

    @Bean("agentChatClient")
    public ChatClient agentChatClient(GoogleGenAiChatModel gemini,
                                      @Lazy SyncMcpToolCallbackProvider mcpToolProvider) {
        return ChatClient.builder(gemini)
                .defaultToolCallbacks(mcpToolProvider)
                .defaultAdvisors(new TokenUsageLoggingAdvisor(), new SimpleLoggerAdvisor())
                .build();
    }

    @Bean("agentOllamaChatClient")
    public ChatClient agentOllamaChatClient(OllamaChatModel ollama,
                                            @Lazy SyncMcpToolCallbackProvider mcpToolProvider) {
        return ChatClient.builder(ollama)
                .defaultToolCallbacks(mcpToolProvider)
                .defaultAdvisors(new TokenUsageLoggingAdvisor(), new SimpleLoggerAdvisor())
                .build();
    }
}