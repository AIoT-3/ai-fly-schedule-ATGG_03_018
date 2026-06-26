package com.nhnacademy.flightmvc.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.core.Ordered;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenUsageLoggingAdvisorTest {

    @Mock ChatClientRequest request;
    @Mock CallAdvisorChain chain;
    @Mock ChatClientResponse response;
    @Mock Prompt prompt;

    TokenUsageLoggingAdvisor advisor;

    @BeforeEach
    void setUp() {
        advisor = new TokenUsageLoggingAdvisor();
    }

    @Test
    void getName_returnsExpectedValue() {
        assertThat(advisor.getName()).isEqualTo("TokenUsageLoggingAdvisor");
    }

    @Test
    void getOrder_isHighestPrecedence() {
        assertThat(advisor.getOrder()).isEqualTo(Ordered.HIGHEST_PRECEDENCE);
    }

    @Test
    void adviseCall_nullChatResponse_returnsResponseAsIs() {
        when(request.prompt()).thenReturn(prompt);
        when(prompt.getInstructions()).thenReturn(List.of());
        when(chain.nextCall(request)).thenReturn(response);
        when(response.chatResponse()).thenReturn(null);

        ChatClientResponse result = advisor.adviseCall(request, chain);

        assertThat(result).isSameAs(response);
        verify(chain).nextCall(request);
    }

    @Test
    void adviseCall_withChatResponse_logsUsageAndReturnsResponse() {
        org.springframework.ai.chat.metadata.Usage usage = mock(org.springframework.ai.chat.metadata.Usage.class);
        org.springframework.ai.chat.metadata.ChatResponseMetadata metadata =
                mock(org.springframework.ai.chat.metadata.ChatResponseMetadata.class);
        ChatResponse chatResponse = mock(ChatResponse.class);

        when(request.prompt()).thenReturn(prompt);
        when(prompt.getInstructions()).thenReturn(List.of());
        when(chain.nextCall(request)).thenReturn(response);
        when(response.chatResponse()).thenReturn(chatResponse);
        when(chatResponse.getResults()).thenReturn(List.of());
        when(chatResponse.getMetadata()).thenReturn(metadata);
        when(metadata.getUsage()).thenReturn(usage);
        when(usage.getPromptTokens()).thenReturn(Math.toIntExact(100L));
        when(usage.getCompletionTokens()).thenReturn(Math.toIntExact(50L));
        when(usage.getTotalTokens()).thenReturn(Math.toIntExact(150L));

        ChatClientResponse result = advisor.adviseCall(request, chain);

        assertThat(result).isSameAs(response);
        verify(usage).getPromptTokens();
        verify(usage).getCompletionTokens();
        verify(usage).getTotalTokens();
    }

    @Test
    void adviseCall_withMultipleMessages_logsMessageCount() {
        org.springframework.ai.chat.messages.Message msg1 = mock(org.springframework.ai.chat.messages.Message.class);
        org.springframework.ai.chat.messages.Message msg2 = mock(org.springframework.ai.chat.messages.Message.class);
        org.springframework.ai.chat.metadata.ChatResponseMetadata metadata =
                mock(org.springframework.ai.chat.metadata.ChatResponseMetadata.class);
        ChatResponse chatResponse = mock(ChatResponse.class);

        when(request.prompt()).thenReturn(prompt);
        when(prompt.getInstructions()).thenReturn(List.of(msg1, msg2));
        when(chain.nextCall(request)).thenReturn(response);
        when(response.chatResponse()).thenReturn(chatResponse);
        when(chatResponse.getResults()).thenReturn(List.of());
        when(chatResponse.getMetadata()).thenReturn(metadata);
        when(metadata.getUsage()).thenReturn(null);

        ChatClientResponse result = advisor.adviseCall(request, chain);
        assertThat(result).isSameAs(response);
    }
}
