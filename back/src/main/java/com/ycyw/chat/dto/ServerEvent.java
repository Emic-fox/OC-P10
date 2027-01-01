package com.ycyw.chat.dto;

/** Tout ce que le serveur envoie sur le WebSocket : un type, et les données correspondantes. */
public record ServerEvent(Type type, Object payload) {

    public enum Type {
        MESSAGE,
        CONVERSATION,
        AVAILABILITY,
        ERROR
    }

    public static ServerEvent message(MessageResponse message) {
        return new ServerEvent(Type.MESSAGE, message);
    }

    public static ServerEvent conversation(ConversationResponse conversation) {
        return new ServerEvent(Type.CONVERSATION, conversation);
    }

    public static ServerEvent availability(boolean advisorAvailable) {
        return new ServerEvent(Type.AVAILABILITY, advisorAvailable);
    }

    public static ServerEvent error(String detail) {
        return new ServerEvent(Type.ERROR, detail);
    }
}