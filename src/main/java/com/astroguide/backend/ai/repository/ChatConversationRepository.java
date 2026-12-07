package com.astroguide.backend.ai.repository;

import com.astroguide.backend.ai.model.ChatConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatConversationRepository
        extends JpaRepository<ChatConversation, Long> {

    List<ChatConversation> findAllByUser_IdOrderByUpdatedAtDesc(Long userId);

    Optional<ChatConversation> findByIdAndUser_Id(Long id, Long userId);

    @Modifying
    @Query(value = """
            UPDATE chat_conversations
            SET updated_at = CURRENT_TIMESTAMP
            WHERE id = :conversationId
            """, nativeQuery = true)
    void updateLastActivity(@Param("conversationId") Long conversationId);
}