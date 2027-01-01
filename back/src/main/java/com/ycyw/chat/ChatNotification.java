package com.ycyw.chat;

import java.util.Set;

import com.ycyw.chat.dto.ServerEvent;

/** Événement interne : « prévenir ces utilisateurs », publié par le métier et traité après l'enregistrement en base. */
record ChatNotification(Set<String> recipientEmails, ServerEvent event) {
}