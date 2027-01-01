package com.ycyw.chat;

import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.ycyw.chat.dto.SendMessageRequest;
import com.ycyw.chat.dto.ServerEvent;

import tools.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

/** Point d'entrée du WebSocket : l'équivalent d'un contrôleur REST. */
@Component
@RequiredArgsConstructor
class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ChatSessionRegistry sessionRegistry;
    private final ChatService chatService;
    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessionRegistry.add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessionRegistry.remove(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage text) {
        String email = ChatSessionRegistry.emailOf(session);
        try {
            chatService.sendMessage(email, objectMapper.readValue(text.getPayload(), SendMessageRequest.class));
        } catch (ResponseStatusException e) {
            sessionRegistry.send(Set.of(email), ServerEvent.error(e.getReason()));
        }
    }
}