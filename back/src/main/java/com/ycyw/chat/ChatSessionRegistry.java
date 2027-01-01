package com.ycyw.chat;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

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

    /** Durée maximale d'un envoi, en millisecondes. Au-delà, la session est jugée trop lente et l'envoi échoue. */
    private static final int SEND_TIMEOUT_MS = 5_000;
    /** Taille maximale des messages en attente d'envoi pour une session, en octets. */
    private static final int BUFFER_SIZE_BYTES = 64 * 1024;

    /** Sessions ouvertes, par identifiant de session. */
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    /**
     * Enregistre une connexion qui vient de s'ouvrir
     * @param session la session WebSocket ouverte
     */
    void add(WebSocketSession session) {
        // Une session WebSocket n'accepte qu'un envoi à la fois : ce décorateur met les autres en file d'attente
        sessions.put(session.getId(),
                new ConcurrentWebSocketSessionDecorator(session, SEND_TIMEOUT_MS, BUFFER_SIZE_BYTES));
    }

    /**
     * Oublie une connexion fermée. Sans effet si elle n'est pas enregistrée.
     * @param session la session WebSocket fermée
     */
    void remove(WebSocketSession session) {
        sessions.remove(session.getId());
    }

    /**
     * Retourne les emails des utilisateurs connectés à ce serveur
     * @return les emails, sans doublon même si un utilisateur a plusieurs connexions
     */
    Set<String> connectedEmails() {
        return sessions.values().stream().map(ChatSessionRegistry::emailOf).collect(Collectors.toSet());
    }

    /**
     * Envoie un événement sur toutes les connexions des utilisateurs donnés.
     * Les utilisateurs non connectés sont ignorés.
     * @param emails les emails des destinataires
     * @param event l'événement à transmettre, converti en JSON
     */
    void send(Set<String> emails, ServerEvent event) {
        TextMessage text = new TextMessage(objectMapper.writeValueAsString(event));
        sessions.values().stream()
                .filter(session -> emails.contains(emailOf(session)))
                .forEach(session -> send(session, text));
    }

    /**
     * Retourne l'email de l'utilisateur connecté sur cette session
     * @param session une session WebSocket authentifiée
     * @return l'email de l'utilisateur
     */
    static String emailOf(WebSocketSession session) {
        return session.getPrincipal().getName();
    }

    /**
     * Envoie un texte sur une session. Un échec est journalisé sans être propagé,
     * pour ne pas bloquer l'envoi aux autres sessions.
     * @param session la session destinataire
     * @param text le message à envoyer
     */
    private void send(WebSocketSession session, TextMessage text) {
        try {
            session.sendMessage(text);
        } catch (IOException | RuntimeException e) {
            // Connexion perdue : le message est déjà en base, il sera relu à la reconnexion
            log.warn("Envoi impossible sur la session {}", session.getId(), e);
        }
    }
}