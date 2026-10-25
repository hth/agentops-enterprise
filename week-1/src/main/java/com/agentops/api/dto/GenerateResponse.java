package com.agentops.api.dto;

import java.util.UUID;

public record GenerateResponse(UUID conversationId, String answer, String status) {
}