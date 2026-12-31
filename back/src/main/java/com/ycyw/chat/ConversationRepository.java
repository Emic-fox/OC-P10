package com.ycyw.chat;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.ycyw.users.User;

interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    @Query("SELECT c FROM Conversation c WHERE c.customer = :customer AND c.status <> CLOSED")
    Optional<Conversation> findOpenByCustomer(User customer);

    /** Les conversations en cours du conseiller : il les a prises en charge et elles ne sont pas terminées. */
    @Query("""
            SELECT c FROM Conversation c JOIN FETCH c.customer
            WHERE c.advisor = :advisor AND c.status <> CLOSED
            ORDER BY c.createdAt
            """)
    List<Conversation> findOpenByAdvisor(User advisor);

    /** Les conversations en attente, de la plus ancienne à la plus récente. */
    @Query("SELECT c FROM Conversation c JOIN FETCH c.customer WHERE c.status = PENDING ORDER BY c.createdAt")
    List<Conversation> findPending();

    /**
     * Assigne la conversation seulement si elle est encore en attente.
     * Si deux conseillers cliquent en même temps, un seul obtient 1, l'autre obtient 0.
     */
    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE Conversation c SET c.advisor = :advisor, c.status = IN_PROGRESS
            WHERE c.id = :id AND c.status = PENDING
            """)
    int assignIfPending(UUID id, User advisor);
}