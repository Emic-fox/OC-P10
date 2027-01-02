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

    /** Longueur maximale d'un message, en caractères. */
    static final int MAX_LENGTH = 2000;

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserService userService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Retourne la conversation active du client donné (ou en crée une)
     * @param customer le client
     * @return sa conversation non terminée, existante ou nouvellement créée
     */
    private Conversation getOrCreateOpenConversation(User customer) {
        return conversationRepository.findOpenByCustomer(customer)
            .orElseGet(() -> conversationRepository.save(new Conversation(customer)));
    }

    /**
     * Retourne la conversation demandée, seulement si l'utilisateur donné est un participant
     * @param conversationId l'identifiant de la conversation
     * @param user l'utilisateur qui demande l'accès
     * @return la conversation
     * @throws ResponseStatusException 404 si la conversation n'existe pas ou si l'utilisateur n'y participe pas
     */
    private Conversation getConversationIfParticipant(UUID conversationId, User user) {
        return conversationRepository.findById(conversationId)
                .filter(conversation -> conversation.hasParticipant(user))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation introuvable"));
    }

    /**
     * Client : sa conversation ouverte, s'il en a une. Conseiller : celles en attente et les siennes.
     * @param email l'email de l'utilisateur connecté
     * @return les conversations à afficher pour cet utilisateur
     * @throws ResponseStatusException 404 si l'utilisateur n'existe pas
     */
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

    /**
     * Retourne l'historique d'une conversation, du message le plus ancien au plus récent
     * @param email l'email de l'utilisateur connecté
     * @param conversationId l'identifiant de la conversation
     * @return les messages de la conversation
     * @throws ResponseStatusException 404 si l'utilisateur ou la conversation n'existe pas, ou s'il n'y participe pas
     */
    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(String email, UUID conversationId) {
        // Vérifie le droit de consultation de la conversation
        Conversation conversation = getConversationIfParticipant(conversationId, userService.getByEmail(email));
        return messageRepository.findByConversation(conversation).stream().map(MessageResponse::from).toList();
    }

    /**
     * Enregistre un message et le notifie aux participants de la conversation.
     * Client : le message va dans sa conversation ouverte, créée au besoin (l'identifiant de la requête est ignoré).
     * Conseiller : le message va dans la conversation indiquée, à laquelle il doit participer.
     * @param email l'email de l'auteur
     * @param request le contenu du message et la conversation visée
     * @throws ResponseStatusException 400 si le message est vide ou trop long,
     *         404 si l'auteur ou la conversation n'existe pas, ou s'il n'y participe pas,
     *         409 si la conversation est terminée
     */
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
        if (conversation.getStatus() == ConversationStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette conversation est terminée");
        }

        Message message = messageRepository.save(new Message(conversation, author, content));

        // Une nouvelle conversation est notifiée à tous les conseillers
        if (conversation.getStatus() == ConversationStatus.PENDING) {
            notifyConversation(conversation);
        }
        notify(participantsOf(conversation), ServerEvent.message(MessageResponse.from(message)));
    }

    /**
     * Assigne une conversation en attente au conseiller donné, et notifie le changement
     * @param email l'email du conseiller
     * @param conversationId l'identifiant de la conversation
     * @return la conversation prise en charge
     * @throws ResponseStatusException 404 si l'utilisateur n'existe pas,
     *         409 si la conversation n'est plus en attente (ou n'existe pas)
     */
    @Transactional
    public ConversationResponse assign(String email, UUID conversationId) {
        User advisor = userService.getByEmail(email);
        if (conversationRepository.assignIfPending(conversationId, advisor) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette conversation n'est plus en attente");
        }
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow();
        // La conversation assignée quitte la liste des conversations en attente des autres conseillers
        notifyConversation(conversation);
        return ConversationResponse.from(conversation);
    }

    /**
     * Le conseiller propose de terminer. Rien n'est fermé tant que le client n'a pas confirmé.
     * @param email l'email du conseiller
     * @param conversationId l'identifiant de la conversation
     * @return la conversation, en attente de confirmation du client
     * @throws ResponseStatusException 404 si l'utilisateur ou la conversation n'existe pas, ou s'il n'y participe pas,
     *         409 si la conversation n'est pas en cours
     */
    @Transactional
    public ConversationResponse requestClosure(String email, UUID conversationId) {
        return changeStatus(email, conversationId,
                ConversationStatus.IN_PROGRESS, ConversationStatus.CLOSURE_REQUESTED);
    }

    /**
     * Le client a encore besoin d'aide : la conversation reprend.
     * @param email l'email du client
     * @param conversationId l'identifiant de la conversation
     * @return la conversation, de nouveau en cours
     * @throws ResponseStatusException 404 si l'utilisateur ou la conversation n'existe pas, ou s'il n'y participe pas,
     *         409 si aucune demande de clôture n'est en attente
     */
    @Transactional
    public ConversationResponse declineClosure(String email, UUID conversationId) {
        return changeStatus(email, conversationId,
                ConversationStatus.CLOSURE_REQUESTED, ConversationStatus.IN_PROGRESS);
    }

    /**
     * Le client confirme la clôture : la conversation est terminée et n'accepte plus de messages.
     * @param email l'email du client
     * @param conversationId l'identifiant de la conversation
     * @return la conversation terminée
     * @throws ResponseStatusException 404 si l'utilisateur ou la conversation n'existe pas, ou s'il n'y participe pas,
     *         409 si aucune demande de clôture n'est en attente
     */
    @Transactional
    public ConversationResponse confirmClosure(String email, UUID conversationId) {
        return changeStatus(email, conversationId,
                ConversationStatus.CLOSURE_REQUESTED, ConversationStatus.CLOSED);
    }

    /**
     * Fait passer une conversation d'un état à un autre, et notifie le changement
     * @param email l'email de l'utilisateur connecté, qui doit participer à la conversation
     * @param conversationId l'identifiant de la conversation
     * @param from l'état dans lequel la conversation doit se trouver
     * @param to le nouvel état
     * @return la conversation modifiée
     * @throws ResponseStatusException 404 si l'utilisateur ou la conversation n'existe pas, ou s'il n'y participe pas,
     *         409 si la conversation n'est pas dans l'état attendu
     */
    private ConversationResponse changeStatus(String email, UUID conversationId,
            ConversationStatus from, ConversationStatus to) {
        Conversation conversation = getConversationIfParticipant(conversationId, userService.getByEmail(email));
        if (conversation.getStatus() != from) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "L'état de la conversation a changé entre-temps");
        }
        conversation.setStatus(to);
        conversationRepository.save(conversation);
        notifyConversation(conversation);
        return ConversationResponse.from(conversation);
    }

    /**
     * Retourne les emails des participants : le client, et le conseiller s'il y en a un
     * @param conversation la conversation
     * @return un ensemble modifiable d'emails
     */
    private Set<String> participantsOf(Conversation conversation) {
        Set<String> emails = new HashSet<>();
        emails.add(conversation.getCustomer().getEmail());
        if (conversation.getAdvisor() != null) {
            emails.add(conversation.getAdvisor().getEmail());
        }
        return emails;
    }

    /**
     * La conversation est notifiée à tous ses participants ainsi qu'à tous les conseillers
     * (pour ajout/retrait de la liste des conversations en attente)
     * @param conversation la conversation créée ou modifiée
     */
    private void notifyConversation(Conversation conversation) {
        Set<String> emails = participantsOf(conversation);
        userService.getAdvisors().forEach(advisor -> emails.add(advisor.getEmail()));
        notify(emails, ServerEvent.conversation(ConversationResponse.from(conversation)));
    }

    /**
     * Envoi d'une notification aux utilisateurs donnés
     * @param emails les emails des destinataires
     * @param event l'événement à leur transmettre
     */
    private void notify(Set<String> emails, ServerEvent event) {
        eventPublisher.publishEvent(new ChatNotification(emails, event));
    }
}