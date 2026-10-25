package com.agentops.api.dto;

import java.time.Instant;
import java.util.UUID;

public record ConversationDTO(
        UUID id,
        UUID tenantId,
        UUID userId,
        String title,
        Instant createdAt,
        Instant updatedAt
) {
}
