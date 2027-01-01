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
import com.ycyw.users.UserService;

import tools.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

/** Point d'entrée du WebSocket : l'équivalent d'un contrôleur REST. */
@Component
@RequiredArgsConstructor
class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ChatSessionRegistry sessionRegistry;
    private final ChatService chatService;
    private final UserService userService;
    private final ObjectMapper objectMapper;

    /**
     * Enregistre la connexion qui vient de s'ouvrir, et notifie la disponibilité des conseillers
     * @param session la session WebSocket ouverte
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessionRegistry.add(session);
        notifyAvailability();
    }

    /**
     * Retire la connexion fermée, et notifie la disponibilité des conseillers
     * @param session la session WebSocket fermée
     * @param status la raison de la fermeture (non utilisée)
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessionRegistry.remove(session);
        notifyAvailability();
    }

    /**
     * Reçoit un message du navigateur et le transmet au métier.
     * Si le métier le refuse, l'erreur est envoyée à son auteur, sur toutes ses connexions.
     * @param session la session de l'auteur
     * @param text le message reçu, au format JSON de {@link SendMessageRequest}
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage text) {
        String email = ChatSessionRegistry.emailOf(session);
        try {
            chatService.sendMessage(email, objectMapper.readValue(text.getPayload(), SendMessageRequest.class));
        } catch (ResponseStatusException e) {
            sessionRegistry.send(Set.of(email), ServerEvent.error(e.getReason()));
        }
    }

    /**
     * Envoie la disponibilité des conseillers à toutes les pages ouvertes.
     * Appelé à chaque ouverture ou fermeture : un conseiller vient peut-être d'arriver ou de partir.
     */
    private void notifyAvailability() {
        Set<String> emails = sessionRegistry.connectedEmails();
        sessionRegistry.send(emails, ServerEvent.availability(userService.hasAdvisorAmong(emails)));
    }
}