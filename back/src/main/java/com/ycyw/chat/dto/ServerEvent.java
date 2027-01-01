package com.ycyw.chat.dto;

/** Tout ce que le serveur envoie sur le WebSocket : un type, et les données correspondantes. */
public record ServerEvent(Type type, Object payload) {

    public enum Type {
        MESSAGE
    }

    public static ServerEvent message(MessageResponse message) {
        return new ServerEvent(Type.MESSAGE, message);
    }
}