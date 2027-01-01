package com.ycyw.chat;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class ChatNotifier {

    private final ChatSessionRegistry sessionRegistry;

    /** Appelé seulement une fois la transaction validée : un message transmis est toujours un message enregistré. */
    @TransactionalEventListener
    void onNotification(ChatNotification notification) {
        sessionRegistry.send(notification.recipientEmails(), notification.event());
    }
}