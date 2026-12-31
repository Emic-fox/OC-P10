package com.ycyw.chat;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ycyw.users.User;

interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    @Query("SELECT c FROM Conversation c WHERE c.customer = :customer AND c.status <> CLOSED")
    Optional<Conversation> findOpenByCustomer(User customer);
}