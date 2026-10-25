package com.agentops.service;

import com.agentops.common.MessageStatus;
import com.agentops.domain.conversation.Message;
import com.agentops.repository.MessageRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public Optional<Message> findById(UUID id) {
        return messageRepository.findById(id);
    }

    public List<Message> findByConversationId(UUID conversationId) {
        return messageRepository.findByConversationId(conversationId);
    }

    public List<Message> findByTenantId(UUID tenantId) {
        return messageRepository.findByTenantId(tenantId);
    }

    public List<Message> findByTenantIdAndConversationId(UUID tenantId, UUID conversationId) {
        return messageRepository.findByTenantIdAndConversationId(tenantId, conversationId);
    }

    @Async
    public CompletableFuture<Message> create(UUID tenantId, UUID conversationId, String role, String content, String status) {
        return CompletableFuture.completedFuture(messageRepository.save(Message.create(tenantId, conversationId, role, content , status)));
    }

    @Async
    public CompletableFuture<Message> update(UUID messageId, UUID tenantId, String content, MessageStatus status) {
        return findByMessageIdAndTenantId(messageId, tenantId).thenApply(m -> m.update(content ,status.name())).thenApply(messageRepository::save);
    }

    @Async
    public CompletableFuture<Message> findByMessageIdAndTenantId(UUID messageId, UUID tenantId) {
        return messageRepository.findByIdAndTenantId(messageId, tenantId);
    }

    public void delete(UUID id) {
        messageRepository.deleteById(id);
    }
}
