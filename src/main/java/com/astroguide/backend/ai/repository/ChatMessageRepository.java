
package com.astroguide.backend.ai.repository;

import com.astroguide.backend.ai.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findAllByConversation_IdOrderByCreatedAtAsc(Long conversationId);

    void deleteAllByConversation_Id(Long conversationId);
}
