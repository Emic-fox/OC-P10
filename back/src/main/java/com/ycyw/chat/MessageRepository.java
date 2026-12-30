package com.ycyw.chat;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface MessageRepository extends JpaRepository<Message, UUID> {
}