package com.iurydev.recaptcha.service;

import com.iurydev.recaptcha.dto.ChatMessageRequest;
import com.iurydev.recaptcha.dto.StartChatRequest;
import com.iurydev.recaptcha.dto.StartChatResponse;
import com.iurydev.recaptcha.model.ChatMessage;
import com.iurydev.recaptcha.model.ChatSession;
import com.iurydev.recaptcha.repository.ChatMessageRepository;
import com.iurydev.recaptcha.repository.ChatSessionRepository;
import jakarta.annotation.PostConstruct; // IMPORTAR
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile; // IMPORTAR

import java.io.IOException; // IMPORTAR
import java.nio.file.Files; // IMPORTAR
import java.nio.file.Path; // IMPORTAR
import java.nio.file.Paths; // IMPORTAR
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ChatService {

    private final ChatMessageRepository messageRepo;
    private final ChatSessionRepository sessionRepo;

    // NOVO: Define o diretório de upload de áudio
    private final Path audioUploadPath = Paths.get("uploads/audio");

    public ChatService(ChatMessageRepository messageRepo, ChatSessionRepository sessionRepo) {
        this.messageRepo = messageRepo;
        this.sessionRepo = sessionRepo;
    }

    // NOVO: Cria o diretório de upload ao iniciar
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(audioUploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Não foi possível criar a pasta de upload de áudio", e);
        }
    }

    // ... (métodos startSession, getSession permanecem iguais) ...
    public StartChatResponse startSession(StartChatRequest req) {
        String sessionId = UUID.randomUUID().toString();
        ChatSession session = new ChatSession(sessionId, req.getName(), req.getPhone());
        sessionRepo.save(session);
        return new StartChatResponse(sessionId, session.getName());
    }

    public Optional<ChatSession> getSession(String sessionId) {
        return sessionRepo.findBySessionId(sessionId);
    }

    // Salva mensagem de TEXTO
    public void saveMessage(ChatMessageRequest req) {
        ChatMessage msg = new ChatMessage();
        msg.setSessionId(req.getSessionId());
        msg.setText(req.getText());
        msg.setType(req.getType());
        msg.setAudioUrl(null); // Garante que é nulo

        messageRepo.save(msg);
    }

    // NOVO: Salva mensagem de ÁUDIO
    public ChatMessage saveAudioMessage(String sessionId, MultipartFile file) throws IOException {
        // 1. Gerar nome único para o arquivo
        String filename = sessionId + "_" + System.currentTimeMillis() + ".webm";
        Path filePath = audioUploadPath.resolve(filename);

        // 2. Salvar o arquivo no disco
        Files.copy(file.getInputStream(), filePath);

        // 3. Gerar a URL pública (definida no WebConfig)
        String audioUrl = "/audio/" + filename;

        // 4. Salvar a referência no banco de dados
        ChatMessage msg = new ChatMessage();
        msg.setSessionId(sessionId);
        msg.setType("sent");
        msg.setAudioUrl(audioUrl);
        msg.setText(null); // Mensagem de áudio não tem texto

        return messageRepo.save(msg);
    }

    public List<ChatMessage> getMessages(String sessionId) {
        return messageRepo.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    public Optional<ChatMessage> getMessageById(Long id) {
        return messageRepo.findById(id);
    }
}
