package com.iurydev.recaptcha.controller;

import com.iurydev.recaptcha.dto.ChatMessageRequest;
import com.iurydev.recaptcha.dto.CreateUserRequest;
import com.iurydev.recaptcha.dto.UserSessionResponse;
import com.iurydev.recaptcha.model.ChatMessage;
import com.iurydev.recaptcha.model.ChatUser;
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
@RequestMapping("/api") // <-- MUDOU: Prefixo global da API
public class ChatController {

    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest req) { // <-- MUDOU
        if (req.getName() == null || req.getName().isEmpty() ||
                req.getPhone() == null || req.getPhone().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "Nome e telefone são obrigatórios"));
        }
        UserSessionResponse response = service.createUser(req); // <-- MUDOU
        return ResponseEntity.ok(response);
    }

    /**
     * @NOVO (O que você pediu)
     * Lista TODOS os usuários do chat.
     * REST: GET /api/users
     */
    @GetMapping("/users")
    public ResponseEntity<List<ChatUser>> getAllUsers() {
        return ResponseEntity.ok(service.getAllUsers());
    }

    /**
     * @NOVO (O que você pediu)
     * Busca um usuário pelo ID do banco (Long).
     * REST: GET /api/users/{id}
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<Object> getUserById(@PathVariable Long id) {
        return service.getUserById(id)
                .<ResponseEntity<Object>>map(user -> ResponseEntity.ok(user))
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Collections.singletonMap("error", "Usuário não encontrado")));
    }

    /**
     * @MANTIDO (Antigo / chat / session / { sessionId })
     * Valida a sessão do front-end usando o UUID.
     * REST: GET /api/users/session/{sessionId}
     */
    @GetMapping("/users/session/{sessionId}")
    public ResponseEntity<?> validateSession(@PathVariable String sessionId) {
        return service.validateSessionByUuid(sessionId) // <-- MUDOU
                .<ResponseEntity<?>>map(session -> {
                    // Retorna só o necessário para o front
                    return ResponseEntity.ok(new UserSessionResponse(session.getSessionId(), session.getName()));
                })
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Collections.singletonMap("error", "Sessão não encontrada")));
    }


    // =======================================================
    // == ENDPOINTS DE MENSAGENS (/api/messages)
    // =======================================================

    /**
     * @MANTIDO (Antigo / chat / messages)
     * Salva uma nova mensagem de TEXTO.
     * REST: POST /api/messages
     */
    @PostMapping("/messages")
    public ResponseEntity<?> saveMessage(@RequestBody ChatMessageRequest req) {
        if (req.getSessionId() == null) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", "sessionId é obrigatório"));
        }
        service.saveMessage(req);
        return ResponseEntity.ok(Collections.singletonMap("success", true));
    }

    /**
     * @MANTIDO (Antigo / chat / messages / audio)
     * Salva uma nova mensagem de ÁUDIO.
     * REST: POST /api/messages/audio
     */
    @PostMapping(value = "/messages/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> saveAudioMessage(
            @RequestParam("sessionId") String sessionId,
            @RequestParam("file") MultipartFile file) {
        // ... (lógica de validação mantida) ...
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

    /**
     * @NOVO (O que você pediu)
     * Lista TODAS as mensagens do banco.
     * REST: GET /api/messages
     */
    @GetMapping("/messages")
    public ResponseEntity<List<ChatMessage>> getAllMessages() {
        return ResponseEntity.ok(service.getAllMessages());
    }

    @GetMapping("/messages/session/{sessionId}")
    public ResponseEntity<List<ChatMessage>> getMessagesBySession(@PathVariable String sessionId) {
        List<ChatMessage> messages = service.getMessagesBySession(sessionId); // <-- MUDOU
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/messages/{id}")
    public ResponseEntity<Object> getMessageById(@PathVariable Long id) {
        return service.getMessageById(id)
                .<ResponseEntity<Object>>map(msg -> ResponseEntity.ok(msg))
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Collections.singletonMap("error", "Mensagem não encontrada")));
    }
}
