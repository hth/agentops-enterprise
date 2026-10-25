package com.agentops.ai.provider;

import com.agentops.ai.AiRequest;
import com.agentops.ai.AiResponse;
import com.agentops.ai.AiService;
import com.agentops.ai.AiServiceException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SpringAiChatService implements AiService {

    private final ChatClient chatClient;

    public SpringAiChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public AiResponse generate(AiRequest request) {
        if (request == null || !StringUtils.hasText(request.userMessage())) {
            throw new IllegalArgumentException("User message must not be empty");
        }

        try {
            var promptBuilder = chatClient.prompt();

            if (StringUtils.hasText(request.systemPrompt())) {
                promptBuilder = promptBuilder.system(request.systemPrompt());
            }

            String answer = promptBuilder
                    .user(request.userMessage())
                    .call()
                    .content();

            if (!StringUtils.hasText(answer)) {
                throw new AiServiceException("The AI provider returned an empty response");
            }

            return new AiResponse(answer, "configured-model");

        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            // Log a sanitized error with a correlation ID.
            // Do not log API keys or full prompts.
            throw new AiServiceException("AI generation failed", ex);
        }
    }
}