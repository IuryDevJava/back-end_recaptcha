package com.iurydev.recaptcha.controller;

import com.iurydev.recaptcha.dto.ChatMessageRequest;
import com.iurydev.recaptcha.dto.StartChatRequest;
import com.iurydev.recaptcha.dto.StartChatResponse;
import com.iurydev.recaptcha.model.ChatMessage;
import com.iurydev.recaptcha.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/*@CrossOrigin(origins = "https://www.icdigitalexperience.com.br")*/
@RestController
@RequestMapping("/chat")
public class ChatController {
    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    @PostMapping("/start")
    public ResponseEntity<?> startChat(@RequestBody StartChatRequest req) {
        if (req.getName() == null || req.getName().isEmpty() ||
                req.getPhone() == null || req.getPhone().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Nome e telefone são obrigatórios"));
        }
        StartChatResponse response = service.startSession(req);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<?> getSession(@PathVariable String sessionId) {
        return service.getSession(sessionId)
                .<ResponseEntity<?>>map(session -> {
                    return ResponseEntity.ok(new StartChatResponse(session.getSessionId(), session.getName()));
                })
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Collections.singletonMap("error", "Sessão não encontrada")));
    }

    @PostMapping("/messages")
    public ResponseEntity<?> saveMessage(@RequestBody ChatMessageRequest req) {
        if (req.getSessionId() == null) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "sessionId é obrigatório"));
        }
        service.saveMessage(req);
        return ResponseEntity.ok(Collections.singletonMap("success", true));
    }

    @PostMapping(value = "/messages/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> saveAudioMessage(
            @RequestParam("sessionId") String sessionId,
            @RequestParam("file") MultipartFile file) {

        if (sessionId == null || sessionId.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "sessionId é obrigatório"));
        }
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Arquivo de áudio é obrigatório"));
        }

        try {
            service.saveAudioMessage(sessionId, file);
            return ResponseEntity.ok(Collections.singletonMap("success", true));
        } catch (IOException e) {
            return ResponseEntity.status(500)
                    .body(Collections.singletonMap("error", "Falha ao salvar o áudio: " + e.getMessage()));
        }
    }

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
