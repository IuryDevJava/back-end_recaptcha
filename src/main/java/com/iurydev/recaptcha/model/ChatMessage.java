package com.iurydev.recaptcha.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_session", nullable = false)
    private String sessionId;

    @Column(columnDefinition = "TEXT")
    private String text;

    @Column(name = "audio_url")
    private String audioUrl;

    @Column(length = 20)
    private String type;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
