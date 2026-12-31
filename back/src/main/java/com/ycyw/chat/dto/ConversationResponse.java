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
        UUID advisorId,
        String advisorName,
        Instant createdAt) {

    public static ConversationResponse from(Conversation conversation) {
        User customer = conversation.getCustomer();
        User advisor = conversation.getAdvisor();
        return new ConversationResponse(
            conversation.getId(),
            conversation.getStatus(),
            customer.getFirstName() + " " + customer.getLastName(),
            advisor == null ? null : advisor.getId(),
            advisor == null ? null : advisor.getFirstName(),
            conversation.getCreatedAt());
    }
}