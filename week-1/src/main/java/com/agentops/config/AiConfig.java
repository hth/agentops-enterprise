package com.agentops.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    ChatClient agentOpsChatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are an assistant in AgentOps Enterprise.
                        Be accurate and concise.
                        If you lack sufficient information, say so.
                        Do not claim to have executed actions or accessed
                        systems unless those capabilities were actually used.
                        """)
                .build();
    }
}
