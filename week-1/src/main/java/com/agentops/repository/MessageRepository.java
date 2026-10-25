package com.agentops.repository;

import com.agentops.domain.conversation.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.scheduling.annotation.Async;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    List<Message> findByConversationId(UUID conversationId);
    List<Message> findByTenantId(UUID tenantId);
    List<Message> findByTenantIdAndConversationId(UUID tenantId, UUID conversationId);

    @Async
    CompletableFuture<Message> findByIdAndTenantId(UUID id, UUID tenantId);
}
