package com.ycyw.chat.dto;

import java.time.Instant;
import java.util.UUID;

import com.ycyw.chat.Message;

public record MessageResponse(
        UUID id,
        UUID conversationId,
        UUID authorId,
        String authorName,
        String content,
        Instant sentAt) {

    public static MessageResponse from(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getConversation().getId(),
                message.getAuthor().getId(),
                message.getAuthor().getFirstName(),
                message.getContent(),
                message.getSentAt());
    }
}