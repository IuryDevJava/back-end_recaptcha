package com.iurydev.recaptcha.service;

import com.iurydev.recaptcha.dto.ChatMessageRequest;
import com.iurydev.recaptcha.dto.CreateUserRequest;
import com.iurydev.recaptcha.dto.UserSessionResponse;
import com.iurydev.recaptcha.model.ChatMessage;
import com.iurydev.recaptcha.model.ChatUser;
import com.iurydev.recaptcha.repository.ChatMessageRepository;
import com.iurydev.recaptcha.repository.ChatUserRepository;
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
    private final ChatUserRepository userRepo;
    private final Path audioUploadPath = Paths.get("uploads/audio");

    public ChatService(ChatMessageRepository messageRepo, ChatUserRepository userRepo) {
        this.messageRepo = messageRepo;
        this.userRepo = userRepo;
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
    public UserSessionResponse createUser(CreateUserRequest req) {
        String sessionId = UUID.randomUUID().toString();
        ChatUser user = new ChatUser(sessionId, req.getName(), req.getPhone());
        userRepo.save(user);
        return new UserSessionResponse(sessionId, user.getName());
    }

    public Optional<ChatUser> validateSessionByUuid(String sessionId) {
        return userRepo.findBySessionId(sessionId);
    }

    public List<ChatUser> getAllUsers() {
        return userRepo.findAll(); // <-- MUDOU
    }

    public Optional<ChatUser> getUserById(Long id) {
        return userRepo.findById(id); // <-- MUDOU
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

    public ChatMessage saveAudioMessage(String sessionId, MultipartFile file) throws IOException {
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

    public List<ChatMessage> getMessagesBySession(String sessionId) {
        return messageRepo.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    public List<ChatMessage> getAllMessages() {
        return messageRepo.findAll();
    }

    public Optional<ChatMessage> getMessageById(Long id) {
        return messageRepo.findById(id);
    }
}
