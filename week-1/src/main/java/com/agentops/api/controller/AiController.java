package com.agentops.api.controller;

import com.agentops.ai.AiRequest;
import com.agentops.ai.AiResponse;
import com.agentops.ai.AiService;
import com.agentops.api.dto.GenerateRequest;
import com.agentops.api.dto.GenerateResponse;
import com.agentops.common.MessageStatus;
import com.agentops.domain.conversation.Conversation;
import com.agentops.domain.conversation.Message;
import com.agentops.security.CurrentUser;
import com.agentops.service.ConversationService;
import com.agentops.service.MessageService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private static final Logger log = LoggerFactory.getLogger(AiController.class);
    private final AiService aiService;
    private final ConversationService conversationService;
    private final MessageService messageService;

    public AiController(AiService aiService, ConversationService conversationService, MessageService messageService) {
        this.aiService = aiService;
        this.conversationService = conversationService;
        this.messageService = messageService;
    }

    @PostMapping("/generate")
    public ResponseEntity<GenerateResponse> generate(@Valid @RequestBody GenerateRequest request, @AuthenticationPrincipal CurrentUser currentUser) {
        UUID userId = currentUser.getId();
        UUID tenantId = currentUser.getTenantId();
        String role = currentUser.getRole();

        CompletableFuture<Conversation> conversationCompletableFuture = conversationService.create(tenantId, userId, request.message());
        CompletableFuture<CompletableFuture<Message>> completableFutureCompletableFuture = conversationCompletableFuture.thenApply(c -> messageService.create(tenantId, c.getId(), role, "", MessageStatus.PENDING.name()));
        try {
            AiResponse response = aiService.generate(new AiRequest("You are an assistant for AgentOps Enterprise.", request.message()));
            completableFutureCompletableFuture.thenApply(c -> c.thenApply(m -> messageService.update(m.getId(), m.getTenantId(), response.text(), MessageStatus.COMPLETED)));
            Conversation conversation = conversationCompletableFuture.join();
            return ResponseEntity.ok(new GenerateResponse(conversation.getId(), response.text(), MessageStatus.COMPLETED.name()));
        } catch (Exception e) {
            log.error("Error generating AI response", e);
            conversationCompletableFuture.thenApply(x -> messageService.create(tenantId, x.getId(), role, "", MessageStatus.FAILED.name()));
            Conversation conversation = conversationCompletableFuture.join();
            return ResponseEntity.internalServerError().body(new GenerateResponse(conversation.getId(), "", MessageStatus.FAILED.name()));
        }

    }
}
