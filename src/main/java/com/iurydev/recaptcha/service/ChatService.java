package com.iurydev.recaptcha.service;

import com.iurydev.recaptcha.dto.ChatMessageRequest;
import com.iurydev.recaptcha.model.ChatMessage;
import com.iurydev.recaptcha.repository.ChatMessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ChatService {

    private final ChatMessageRepository repo;

    public ChatService(ChatMessageRepository repo) {
        this.repo = repo;
    }

    public void saveMessage(ChatMessageRequest req) {
        ChatMessage msg = new ChatMessage();
        msg.setSessionId(req.getSessionId());
        msg.setText(req.getText());
        msg.setType(req.getType());

        repo.save(msg);
    }

    public List<ChatMessage> getMessages(String sessionId) {
        return repo.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    public Optional<ChatMessage> getMessageById(Long id) {
        return repo.findById(id);
    }
}
