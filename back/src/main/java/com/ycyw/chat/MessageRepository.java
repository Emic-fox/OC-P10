package com.ycyw.chat;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface MessageRepository extends JpaRepository<Message, UUID> {
    @Query("""
        SELECT m FROM Message m JOIN FETCH m.author
        WHERE m.conversation = :conversation
        ORDER BY m.sentAt
        """)
    List<Message> findByConversation(Conversation conversation);
}