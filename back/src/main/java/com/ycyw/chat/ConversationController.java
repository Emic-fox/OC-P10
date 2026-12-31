package com.ycyw.chat;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ycyw.chat.dto.ConversationResponse;
import com.ycyw.chat.dto.MessageResponse;
import com.ycyw.chat.dto.SendMessageRequest;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
class ConversationController {

    private final ChatService chatService;

    @GetMapping
    List<ConversationResponse> getConversations(Principal principal) {
        return chatService.getConversations(principal.getName());
    }

    @GetMapping("/{id}/messages")
    List<MessageResponse> getMessages(@PathVariable UUID id, Principal principal) {
        return chatService.getMessages(principal.getName(), id);
    }

    /** Envoi d'un message par le client. */
    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    void sendMessage(@RequestBody SendMessageRequest request, Principal principal) {
        chatService.sendMessage(principal.getName(), request);
    }

    @PostMapping("/{id}/assignment")
    ConversationResponse assign(@PathVariable UUID id, Principal principal) {
        return chatService.assign(principal.getName(), id);
    }
}