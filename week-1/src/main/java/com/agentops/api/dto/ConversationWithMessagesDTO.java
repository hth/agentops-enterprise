package com.agentops.api.dto;

import java.util.List;

public record ConversationWithMessagesDTO(
        ConversationDTO conversation,
        List<MessageDTO> messages
) {
}
