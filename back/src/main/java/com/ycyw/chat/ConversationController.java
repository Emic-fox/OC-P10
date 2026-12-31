package com.ycyw.chat;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ycyw.chat.dto.SendMessageRequest;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
class ConversationController {

    private final ChatService chatService;

    /** Envoi d'un message par le client. */
    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    void sendMessage(@RequestBody SendMessageRequest request, Principal principal) {
        chatService.sendMessage(principal.getName(), request);
    }
}