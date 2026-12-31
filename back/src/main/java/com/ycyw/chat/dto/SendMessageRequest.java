package com.ycyw.chat.dto;

import java.util.UUID;

/** Message envoyé par le navigateur. */
public record SendMessageRequest(
        UUID conversationId,
        String content) {
}