package com.agentops.api.controller;

import com.agentops.api.dto.ConversationDTO;
import com.agentops.api.dto.ConversationWithMessagesDTO;
import com.agentops.api.dto.CreateConversationRequest;
import com.agentops.api.dto.MessageDTO;
import com.agentops.domain.conversation.Conversation;
import com.agentops.domain.conversation.Message;
import com.agentops.security.CurrentUser;
import com.agentops.service.ConversationService;
import com.agentops.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;
    private final MessageService messageService;

    public ConversationController(ConversationService conversationService, MessageService messageService) {
        this.conversationService = conversationService;
        this.messageService = messageService;
    }

    @GetMapping
    public List<ConversationDTO> listByUser(@AuthenticationPrincipal CurrentUser currentUser) {
        UUID tenantId = currentUser.getTenantId();
        UUID userId = currentUser.getId();
        return conversationService.findByTenantIdAndUserId(tenantId, userId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConversationDTO> findById(@PathVariable UUID id, @AuthenticationPrincipal CurrentUser currentUser) {
        UUID tenantId = currentUser.getTenantId();
        return conversationService.findById(id)
                .filter(conversation -> conversation.getTenantId().equals(tenantId))
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ConversationDTO> create(@Valid @RequestBody CreateConversationRequest request, @AuthenticationPrincipal CurrentUser currentUser) {
        UUID tenantId = currentUser.getTenantId();
        UUID userId = currentUser.getId();

        Conversation conversation = conversationService.create(tenantId, userId, request.title()).join();
        return ResponseEntity.ok(toDTO(conversation));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal CurrentUser currentUser) {
        UUID tenantId = currentUser.getTenantId();
        Optional<Conversation> conversation = conversationService.findById(id)
                .filter(c -> c.getTenantId().equals(tenantId));
        if (conversation.isPresent()) {
            conversationService.delete(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<ConversationWithMessagesDTO> getMessages(@PathVariable UUID id, @AuthenticationPrincipal CurrentUser currentUser) {
        UUID tenantId = currentUser.getTenantId();
        return conversationService.findById(id)
                .filter(conversation -> conversation.getTenantId().equals(tenantId))
                .map(conversation -> new ConversationWithMessagesDTO(
                        toDTO(conversation),
                        messageService.findByConversationId(id).stream().map(this::toDTO).collect(Collectors.toList())
                ))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private ConversationDTO toDTO(Conversation conversation) {
        return new ConversationDTO(
                conversation.getId(),
                conversation.getTenantId(),
                conversation.getUserId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }

    private MessageDTO toDTO(Message message) {
        return new MessageDTO(
                message.getId(),
                message.getConversationId(),
                message.getRole(),
                message.getContent(),
                message.getCreatedAt()
        );
    }
}
