package com.iurydev.recaptcha.controller;

import com.iurydev.recaptcha.dto.CaptchaResponse;
import com.iurydev.recaptcha.dto.ValidateCaptchaRequest;
import com.iurydev.recaptcha.service.CaptchaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
@RequestMapping("/validate-captcha")
public class CaptchaController {
    private final CaptchaService service;

    public CaptchaController(CaptchaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> validateCaptcha(@RequestBody ValidateCaptchaRequest req) {

        if (req.getToken() == null || req.getToken().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new CaptchaResponse(false, 0.0, Collections.emptyList(), null, "Token não enviado"));
        }

        CaptchaResponse resp = service.validateCaptcha(req.getToken());
        return ResponseEntity.ok(resp);
    }
}
