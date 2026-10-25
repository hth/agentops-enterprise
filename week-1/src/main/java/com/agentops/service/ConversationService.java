package com.agentops.service;

import com.agentops.domain.conversation.Conversation;
import com.agentops.repository.ConversationRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final CurrentTenantService currentTenantService;

    public ConversationService(ConversationRepository conversationRepository, CurrentTenantService currentTenantService) {
        this.conversationRepository = conversationRepository;
        this.currentTenantService = currentTenantService;
    }

    public Optional<Conversation> findById(UUID id) {
        return conversationRepository.findById(id);
    }

    public List<Conversation> findByTenantId(UUID tenantId) {
        return conversationRepository.findByTenantId(tenantId);
    }

    public List<Conversation> findByUserId(UUID userId) {
        return conversationRepository.findByUserId(userId);
    }

    public List<Conversation> findByTenantIdAndUserId(UUID tenantId, UUID userId) {
        return conversationRepository.findByTenantIdAndUserId(tenantId, userId);
    }

    @Async
    public CompletableFuture<Conversation> create(UUID tenantId, UUID userId, String title) {
        return CompletableFuture.completedFuture(conversationRepository.save(Conversation.create(tenantId, userId, title)));
    }

    public void delete(UUID id) {
        conversationRepository.deleteById(id);
    }
}
