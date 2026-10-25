package com.agentops.api.dto;

import java.time.Instant;
import java.util.UUID;

public record MessageDTO(
        UUID id,
        UUID conversationId,
        String role,
        String content,
        Instant createdAt
) {
}
