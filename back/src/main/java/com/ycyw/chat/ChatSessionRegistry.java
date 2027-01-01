package com.ycyw.chat;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

import com.ycyw.chat.dto.ServerEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

/** Connexions WebSocket ouvertes sur ce serveur. Un utilisateur peut en avoir plusieurs (deux onglets). */
@Slf4j
@Component
@RequiredArgsConstructor
class ChatSessionRegistry {

    private static final int SEND_TIMEOUT_MS = 5_000;
    private static final int BUFFER_SIZE_BYTES = 64 * 1024;

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    void add(WebSocketSession session) {
        // Une session WebSocket n'accepte qu'un envoi à la fois : ce décorateur met les autres en file d'attente
        sessions.put(session.getId(),
                new ConcurrentWebSocketSessionDecorator(session, SEND_TIMEOUT_MS, BUFFER_SIZE_BYTES));
    }

    void remove(WebSocketSession session) {
        sessions.remove(session.getId());
    }

    void send(Set<String> emails, ServerEvent event) {
        TextMessage text = new TextMessage(objectMapper.writeValueAsString(event));
        sessions.values().stream()
                .filter(session -> emails.contains(emailOf(session)))
                .forEach(session -> send(session, text));
    }

    static String emailOf(WebSocketSession session) {
        return session.getPrincipal().getName();
    }

    private void send(WebSocketSession session, TextMessage text) {
        try {
            session.sendMessage(text);
        } catch (IOException | RuntimeException e) {
            // Connexion perdue : le message est déjà en base, il sera relu à la reconnexion
            log.warn("Envoi impossible sur la session {}", session.getId(), e);
        }
    }
}