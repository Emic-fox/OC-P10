package com.ycyw.chat.dto;

import java.time.Instant;
import java.util.UUID;

import com.ycyw.chat.Conversation;
import com.ycyw.chat.ConversationStatus;
import com.ycyw.users.User;

public record ConversationResponse(
        UUID id,
        ConversationStatus status,
        String customerName,
        Instant createdAt) {

    public static ConversationResponse from(Conversation conversation) {
        User customer = conversation.getCustomer();
        return new ConversationResponse(
            conversation.getId(),
            conversation.getStatus(),
            customer.getFirstName() + " " + customer.getLastName(),
            conversation.getCreatedAt());
    }
}