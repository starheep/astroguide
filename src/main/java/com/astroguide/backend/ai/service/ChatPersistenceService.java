package com.astroguide.backend.ai.service;

import com.astroguide.backend.ai.dto.ChatMessageResponse;
import com.astroguide.backend.ai.dto.ConversationDetail;
import com.astroguide.backend.ai.dto.ConversationSummary;
import com.astroguide.backend.ai.model.ChatConversation;
import com.astroguide.backend.ai.model.ChatMessage;
import com.astroguide.backend.ai.repository.ChatConversationRepository;
import com.astroguide.backend.ai.repository.ChatMessageRepository;
import com.astroguide.backend.user.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatPersistenceService {

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;

    public ChatPersistenceService(
            ChatConversationRepository conversationRepository,
            ChatMessageRepository messageRepository
    ) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public ChatConversation createConversation(User user) {
        return conversationRepository.save(
                new ChatConversation(user, "New Conversation")
        );
    }

    @Transactional(readOnly = true)
    public ChatConversation getConversation(Long conversationId, Long userId) {
        return conversationRepository.findByIdAndUser_Id(conversationId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Conversation not found.")
                );
    }

    @Transactional(readOnly = true)
    public List<ChatConversation> getUserConversations(Long userId) {
        return conversationRepository.findAllByUser_IdOrderByUpdatedAtDesc(userId);
    }

    @Transactional
    public ChatMessage saveMessage(
            ChatConversation conversation,
            ChatMessage.Role role,
            String content
    ) {
        ChatMessage savedMessage = messageRepository.save(
                new ChatMessage(conversation, role, content)
        );

        conversationRepository.updateLastActivity(conversation.getId());

        return savedMessage;
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> getMessages(Long conversationId) {
        return messageRepository
                .findAllByConversation_IdOrderByCreatedAtAsc(conversationId);
    }

    @Transactional
    public void deleteConversation(ChatConversation conversation) {
        conversationRepository.delete(conversation);
    }

    // Return conversation summaries belonging to a user.
    @Transactional(readOnly = true)
    public List<ConversationSummary> getConversationSummaries(Long userId) {
        return getUserConversations(userId)
                .stream()
                .map(conversation -> new ConversationSummary(
                        conversation.getId(),
                        conversation.getTitle(),
                        conversation.getCreatedAt(),
                        conversation.getUpdatedAt()
                ))
                .toList();
    }

    // Return one conversation and its messages after checking ownership.
    @Transactional(readOnly = true)
    public ConversationDetail getConversationDetail(
            Long conversationId,
            Long userId
    ) {
        ChatConversation conversation =
                getConversation(conversationId, userId);

        List<ChatMessageResponse> messages = getMessages(conversationId)
                .stream()
                .map(message -> new ChatMessageResponse(
                        message.getId(),
                        message.getRole().name(),
                        message.getContent(),
                        message.getCreatedAt()
                ))
                .toList();

        return new ConversationDetail(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt(),
                messages
        );
    }
}