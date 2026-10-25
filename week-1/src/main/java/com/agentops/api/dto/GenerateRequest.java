package com.agentops.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateRequest(
        @NotBlank
        @Size(max = 12000)
        String message
) {
}