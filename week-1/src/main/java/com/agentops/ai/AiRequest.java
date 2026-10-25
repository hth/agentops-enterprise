package com.agentops.ai;

public record AiRequest(
        String systemPrompt,
        String userMessage
) {
}