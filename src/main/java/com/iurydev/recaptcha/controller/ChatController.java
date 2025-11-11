package com.iurydev.recaptcha.controller;

import com.iurydev.recaptcha.dto.ChatMessageRequest;
import com.iurydev.recaptcha.model.ChatMessage;
import com.iurydev.recaptcha.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/chat")
public class ChatController {
    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    // Salvar mensagem
    @PostMapping("/messages")
    public ResponseEntity<?> saveMessage(@RequestBody ChatMessageRequest req) {
        if (req.getSessionId() == null) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "sessionId é obrigatório"));
        }

        service.saveMessage(req);
        return ResponseEntity.ok(Collections.singletonMap("success", true));
    }

    // Buscar todas mensagens de uma sessão
    @GetMapping("/messages/session/{sessionId}")
    public ResponseEntity<List<ChatMessage>> getMessagesBySession(@PathVariable String sessionId) {
        List<ChatMessage> messages = service.getMessages(sessionId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/messages/id/{id}")
    public ResponseEntity<Object> getMessageById(@PathVariable Long id) {
        return service.getMessageById(id)
                .<ResponseEntity<Object>>map(msg -> ResponseEntity.ok(msg))
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Collections.singletonMap("error", "Mensagem não encontrada")));
    }
}
