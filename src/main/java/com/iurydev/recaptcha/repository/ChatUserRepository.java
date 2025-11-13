package com.iurydev.recaptcha.repository;

import com.iurydev.recaptcha.model.ChatUser; // <-- MUDOU
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// A interface agora gerencia a entidade ChatUser
public interface ChatUserRepository extends JpaRepository<ChatUser, Long> { // <-- MUDOU

    Optional<ChatUser> findBySessionId(String sessionId);


}
