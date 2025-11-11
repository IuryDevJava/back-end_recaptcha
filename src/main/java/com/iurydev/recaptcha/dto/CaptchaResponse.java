package com.iurydev.recaptcha.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CaptchaResponse {
    private boolean success;
    private Double score;
    private List<String> reasons;
    private String message;
    private String error;
}
