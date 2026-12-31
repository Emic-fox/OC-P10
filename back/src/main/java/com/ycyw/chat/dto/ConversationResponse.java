package com.ycyw.chat.dto;

import java.time.Instant;
import java.util.UUID;

import com.ycyw.chat.Conversation;
import com.ycyw.chat.ConversationStatus;

public record ConversationResponse(
        UUID id,
        ConversationStatus status,
        Instant createdAt) {

    public static ConversationResponse from(Conversation conversation) {
        return new ConversationResponse(
                conversation.getId(), conversation.getStatus(), conversation.getCreatedAt());
    }
}