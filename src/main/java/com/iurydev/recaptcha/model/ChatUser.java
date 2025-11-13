package com.iurydev.recaptcha.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
@Table(name = "chat_users")
public class ChatUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // ID numérico do banco

    @Column(name = "session_id", nullable = false, unique = true)
    private String sessionId; // O UUID que o front usa

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public ChatUser(String sessionId, String name, String phone) { // <-- MUDOU
        this.sessionId = sessionId;
        this.name = name;
        this.phone = phone;
        this.createdAt = LocalDateTime.now();
    }
}
