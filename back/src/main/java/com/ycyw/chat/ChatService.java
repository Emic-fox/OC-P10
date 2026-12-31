package com.ycyw.chat;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ycyw.chat.dto.SendMessageRequest;
import com.ycyw.users.User;
import com.ycyw.users.UserService;

import lombok.RequiredArgsConstructor;

/** Règles métier du tchat. Ne connaît pas le WebSocket. */
@Service
@RequiredArgsConstructor
class ChatService {

    static final int MAX_LENGTH = 2000;

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserService userService;

    private Conversation getOrCreateOpenConversation(User customer) {
        return conversationRepository.findOpenByCustomer(customer)
                .orElseGet(() -> conversationRepository.save(new Conversation(customer)));
    }

    @Transactional
    public void sendMessage(String email, SendMessageRequest request) {
        String content = request.content() == null ? "" : request.content().strip();
        if (content.isEmpty() || content.length() > MAX_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le message doit contenir entre 1 et " + MAX_LENGTH + " caractères");
        }

        User author = userService.getByEmail(email);
        Conversation conversation = getOrCreateOpenConversation(author);
        messageRepository.save(new Message(conversation, author, content));
    }
}