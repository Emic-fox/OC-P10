package com.ycyw.chat;

import java.time.Instant;
import java.util.UUID;

import com.ycyw.users.User;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Échange entre un client et le service client. Sans conseiller tant que personne ne l'a prise en charge. */
@Entity
@Table(name = "conversations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    private User advisor;

    @Setter
    @Enumerated(EnumType.STRING)
    private ConversationStatus status = ConversationStatus.PENDING;

    private Instant createdAt = Instant.now();

    public Conversation(User customer) {
        this.customer = customer;
    }

    public boolean hasParticipant(User user) {
        return (customer != null && customer.getId().equals(user.getId())) 
            || (advisor != null && advisor.getId().equals(user.getId()));
    }
}