package com.ycyw.chat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ycyw.chat.dto.ConversationResponse;
import com.ycyw.chat.dto.MessageResponse;
import com.ycyw.chat.dto.SendMessageRequest;
import com.ycyw.chat.dto.ServerEvent;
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
    private final ApplicationEventPublisher eventPublisher;

    private Conversation getOrCreateOpenConversation(User customer) {
        return conversationRepository.findOpenByCustomer(customer)
            .orElseGet(() -> conversationRepository.save(new Conversation(customer)));
    }

    private Conversation getConversationIfParticipant(UUID conversationId, User user) {
        return conversationRepository.findById(conversationId)
                .filter(conversation -> conversation.hasParticipant(user))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation introuvable"));
    }

    /** Client : sa conversation ouverte, s'il en a une. Conseiller : celles en attente et les siennes. */
    @Transactional(readOnly = true)
    public List<ConversationResponse> getConversations(String email) {
        User user = userService.getByEmail(email);
        List<Conversation> conversations = user.isCustomer()
                ? conversationRepository.findOpenByCustomer(user).stream().toList()
                : Stream.concat(
                    conversationRepository.findPending().stream(),
                    conversationRepository.findOpenByAdvisor(user).stream()
                ).toList();
        return conversations.stream().map(ConversationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(String email, UUID conversationId) {
        // Vérifie le droit de consultation de la conversation
        Conversation conversation = getConversationIfParticipant(conversationId, userService.getByEmail(email));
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
        Conversation conversation = author.isCustomer()
            ? getOrCreateOpenConversation(author)
            : getConversationIfParticipant(request.conversationId(), author);
        Message message = messageRepository.save(new Message(conversation, author, content));

        notify(participantsOf(conversation), ServerEvent.message(MessageResponse.from(message)));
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

    private Set<String> participantsOf(Conversation conversation) {
        Set<String> emails = new HashSet<>();
        emails.add(conversation.getCustomer().getEmail());
        if (conversation.getAdvisor() != null) {
            emails.add(conversation.getAdvisor().getEmail());
        }
        return emails;
    }

    private void notify(Set<String> emails, ServerEvent event) {
        eventPublisher.publishEvent(new ChatNotification(emails, event));
    }
}