package com.ycyw.chat;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ycyw.chat.dto.ConversationResponse;
import com.ycyw.chat.dto.MessageResponse;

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

    @PostMapping("/{id}/assignment")
    ConversationResponse assign(@PathVariable UUID id, Principal principal) {
        return chatService.assign(principal.getName(), id);
    }

    @PostMapping("/{id}/closure-request")
    ConversationResponse requestClosure(@PathVariable UUID id, Principal principal) {
        return chatService.requestClosure(principal.getName(), id);
    }

    @DeleteMapping("/{id}/closure-request")
    ConversationResponse declineClosure(@PathVariable UUID id, Principal principal) {
        return chatService.declineClosure(principal.getName(), id);
    }

    @PostMapping("/{id}/closure")
    ConversationResponse confirmClosure(@PathVariable UUID id, Principal principal) {
        return chatService.confirmClosure(principal.getName(), id);
    }
}