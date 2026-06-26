package com.nhnacademy.flightmvc.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.core.Ordered;

/**
 * LLM 호출마다 누적 메시지 수·툴 호출·토큰 사용량을 로깅하는 {@link CallAdvisor}.
 *
 * <p>{@code agentChatClient}에만 등록되며, A2A 검색 흐름에서 MCP 툴 호출 여부와
 * 입력/출력 토큰 수를 DEBUG 로그로 확인할 수 있다.
 *
 * @see com.nhnacademy.flightmvc.config.ChatClientConfig
 */
@Slf4j
public class TokenUsageLoggingAdvisor implements CallAdvisor {

    /**
     * LLM 호출 전후에 메시지 수, 툴 호출 목록, 토큰 사용량을 로깅한다.
     */
    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        int msgCount = request.prompt().getInstructions().size();
        log.info("▶ [LLM 호출] 누적 메시지 수: {} (많을수록 컨텍스트 토큰 누적)", msgCount);

        ChatClientResponse response = chain.nextCall(request);

        ChatResponse chatResponse = response.chatResponse();
        if (chatResponse == null) return response;

        chatResponse.getResults().stream()
                .map(g -> g.getOutput())
                .filter(msg -> msg.getToolCalls() != null && !msg.getToolCalls().isEmpty())
                .flatMap(msg -> msg.getToolCalls().stream())
                .forEach(tc -> log.info("  └ [툴 호출 결정] → {}", tc.name()));

        Usage usage = chatResponse.getMetadata().getUsage();
        if (usage != null) {
            log.info("◀ [LLM 응답] 입력토큰: {}, 출력토큰: {}, 합계: {}",
                    usage.getPromptTokens(),
                    usage.getCompletionTokens(),
                    usage.getTotalTokens());
        }

        return response;
    }

    @Override
    public String getName() {
        return "TokenUsageLoggingAdvisor";
    }

    /** 가장 먼저 실행되어 전체 호출 구간을 감싼다. */
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}