package com.iurydev.recaptcha.dto;

import lombok.Data;

@Data
public class ChatMessageRequest {
    private String sessionId;
    private String text;
    private String type;
}
