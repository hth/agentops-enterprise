package com.agentops.api.controller;

import com.agentops.ai.AiRequest;
import com.agentops.ai.AiResponse;
import com.agentops.ai.AiService;
import com.agentops.api.dto.GenerateRequest;
import com.agentops.api.dto.GenerateResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/generate")
    public GenerateResponse generate(
            @Valid @RequestBody GenerateRequest request) {

        AiResponse response = aiService.generate(
                new AiRequest(
                        "You are an assistant for AgentOps Enterprise.",
                        request.message()
                )
        );

        return new GenerateResponse(response.text());
    }
}
