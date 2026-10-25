package com.agentops.ai.provider;

import com.agentops.ai.AiRequest;
import com.agentops.ai.AiResponse;
import com.agentops.ai.AiService;
import com.agentops.ai.AiServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpringAiChatServiceTest {

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec chatClientRequestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    private SpringAiChatService springAiChatService;

    @BeforeEach
    void setUp() {
        when(chatClientBuilder.build()).thenReturn(chatClient);
        springAiChatService = new SpringAiChatService(chatClientBuilder);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when request is null")
    void shouldThrowWhenRequestIsNull() {
        assertThatThrownBy(() -> springAiChatService.generate(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User message must not be empty");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when user message is empty")
    void shouldThrowWhenUserMessageIsEmpty() {
        AiRequest request = new AiRequest(null, "");

        assertThatThrownBy(() -> springAiChatService.generate(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User message must not be empty");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when user message is blank")
    void shouldThrowWhenUserMessageIsBlank() {
        AiRequest request = new AiRequest(null, "   ");

        assertThatThrownBy(() -> springAiChatService.generate(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User message must not be empty");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when user message is null")
    void shouldThrowWhenUserMessageIsNull() {
        AiRequest request = new AiRequest("You are helpful", null);

        assertThatThrownBy(() -> springAiChatService.generate(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User message must not be empty");
    }

    @Test
    @DisplayName("Should generate response with user message only")
    void shouldGenerateResponseWithUserMessageOnly() {
        AiRequest request = new AiRequest(null, "What is Java?");
        String expectedAnswer = "Java is a programming language.";

        when(chatClient.prompt()).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.user(anyString())).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn(expectedAnswer);

        AiResponse response = springAiChatService.generate(request);

        assertThat(response).isNotNull();
        assertThat(response.text()).isEqualTo(expectedAnswer);
        assertThat(response.model()).isEqualTo("configured-model");

        verify(chatClient, times(1)).prompt();
        verify(chatClientRequestSpec, times(1)).user("What is Java?");
        verify(chatClientRequestSpec, times(1)).call();
        verify(callResponseSpec, times(1)).content();
    }

    @Test
    @DisplayName("Should generate response with system prompt and user message")
    void shouldGenerateResponseWithSystemPrompt() {
        AiRequest request = new AiRequest("You are a Java expert.", "Explain generics.");
        String expectedAnswer = "Generics provide type safety.";

        when(chatClient.prompt()).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.system(anyString())).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.user(anyString())).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn(expectedAnswer);

        AiResponse response = springAiChatService.generate(request);

        assertThat(response).isNotNull();
        assertThat(response.text()).isEqualTo(expectedAnswer);
        assertThat(response.model()).isEqualTo("configured-model");

        verify(chatClient, times(1)).prompt();
        verify(chatClientRequestSpec, times(1)).system("You are a Java expert.");
        verify(chatClientRequestSpec, times(1)).user("Explain generics.");
        verify(chatClientRequestSpec, times(1)).call();
        verify(callResponseSpec, times(1)).content();
    }

    @Test
    @DisplayName("Should throw AiServiceException when AI returns empty response")
    void shouldThrowWhenAiReturnsEmptyResponse() {
        AiRequest request = new AiRequest(null, "Hello");

        when(chatClient.prompt()).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.user(anyString())).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn("");

        assertThatThrownBy(() -> springAiChatService.generate(request))
                .isInstanceOf(AiServiceException.class)
                .hasMessage("The AI provider returned an empty response");
    }

    @Test
    @DisplayName("Should throw AiServiceException when AI returns blank response")
    void shouldThrowWhenAiReturnsBlankResponse() {
        AiRequest request = new AiRequest(null, "Hello");

        when(chatClient.prompt()).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.user(anyString())).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn("   ");

        assertThatThrownBy(() -> springAiChatService.generate(request))
                .isInstanceOf(AiServiceException.class)
                .hasMessage("The AI provider returned an empty response");
    }

    @Test
    @DisplayName("Should throw AiServiceException when AI call fails")
    void shouldThrowWhenAiCallFails() {
        AiRequest request = new AiRequest(null, "Hello");

        when(chatClient.prompt()).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.user(anyString())).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.call()).thenThrow(new RuntimeException("Connection timeout"));

        assertThatThrownBy(() -> springAiChatService.generate(request))
                .isInstanceOf(AiServiceException.class)
                .hasMessage("AI generation failed")
                .hasCauseInstanceOf(RuntimeException.class)
                .hasRootCauseMessage("Connection timeout");
    }

    @Test
    @DisplayName("Should rethrow AiServiceException without wrapping")
    void shouldRethrowAiServiceException() {
        AiRequest request = new AiRequest(null, "Hello");

        when(chatClient.prompt()).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.user(anyString())).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.call()).thenThrow(new AiServiceException("Upstream AI error"));

        assertThatThrownBy(() -> springAiChatService.generate(request))
                .isInstanceOf(AiServiceException.class)
                .hasMessage("Upstream AI error");
    }

    @Test
    @DisplayName("Should handle system prompt that is blank string")
    void shouldHandleBlankSystemPrompt() {
        AiRequest request = new AiRequest("   ", "What is Spring?");
        String expectedAnswer = "Spring is a framework.";

        when(chatClient.prompt()).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.user(anyString())).thenReturn(chatClientRequestSpec);
        when(chatClientRequestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn(expectedAnswer);

        AiResponse response = springAiChatService.generate(request);

        assertThat(response.text()).isEqualTo(expectedAnswer);
        verify(chatClientRequestSpec, never()).system(anyString());
    }

    @Test
    void shouldReturnGeneratedAnswer() {
        AiService aiService = request ->
                new AiResponse(
                        "Investigate the order queue.",
                        "test-model"
                );

        AiResponse response = aiService.generate(
                new AiRequest(
                        "You are an operations assistant.",
                        "Why are orders delayed?"
                )
        );

        assertEquals(
                "Investigate the order queue.",
                response.text()
        );
    }
}
