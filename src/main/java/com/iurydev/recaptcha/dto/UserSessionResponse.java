package com.iurydev.recaptcha.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserSessionResponse {
    private String sessionId;
    private String name;
}
