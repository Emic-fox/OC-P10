package com.ycyw.chat;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ycyw.chat.dto.ConversationResponse;
import com.ycyw.chat.dto.MessageResponse;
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

    /** Client : sa conversation ouverte, s'il en a une. Conseiller : celles en attente. */
    @Transactional(readOnly = true)
    public List<ConversationResponse> getConversations(String email) {
        User user = userService.getByEmail(email);
        List<Conversation> conversations = user.isCustomer()
                ? conversationRepository.findOpenByCustomer(user).stream().toList()
                : conversationRepository.findPending();
        return conversations.stream().map(ConversationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(String email, UUID conversationId) {
        User user = userService.getByEmail(email);
        // Vérifie le droit de consultation de la conversation
        Conversation conversation = conversationRepository.findById(conversationId)
                .filter(c -> c.hasParticipant(user))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation introuvable"));
        return messageRepository.findByConversation(conversation).stream().map(MessageResponse::from).toList();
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

    @Transactional
    public ConversationResponse assign(String email, UUID conversationId) {
        User advisor = userService.getByEmail(email);
        if (conversationRepository.assignIfPending(conversationId, advisor) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette conversation n'est plus en attente");
        }
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow();
        return ConversationResponse.from(conversation);
    }
}