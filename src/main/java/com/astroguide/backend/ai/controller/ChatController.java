package com.astroguide.backend.ai.controller;

import com.astroguide.backend.ai.dto.ChatRequest;
import com.astroguide.backend.ai.dto.ChatResponse;
import com.astroguide.backend.ai.dto.ConversationDetail;
import com.astroguide.backend.ai.dto.ConversationSummary;
import com.astroguide.backend.ai.service.AuthenticatedUserService;
import com.astroguide.backend.ai.service.ChatPersistenceService;
import com.astroguide.backend.ai.service.ChatService;
import com.astroguide.backend.user.User;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class ChatController {

    private final ChatService chatService;
    private final ChatPersistenceService chatPersistenceService;
    private final AuthenticatedUserService authenticatedUserService;

    public ChatController(
            ChatService chatService,
            ChatPersistenceService chatPersistenceService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.chatService = chatService;
        this.chatPersistenceService = chatPersistenceService;
        this.authenticatedUserService = authenticatedUserService;
    }

    // Existing non-streaming chat endpoint.
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        User user = authenticatedUserService.getCurrentUser(jwt);

        var result = chatService.chat(
                user,
                request.conversationId(),
                request.birthProfileId(),
                request.message()
        );

        return ResponseEntity.ok(
                new ChatResponse(result.conversationId(), result.reply())
        );
    }

    // Streaming chat endpoint using Spring MVC SseEmitter.
    @PostMapping(
            value = "/chat/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter chatStream(
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        User user = authenticatedUserService.getCurrentUser(jwt);

        ChatService.ChatStream chatStream = chatService.chatStream(
                user,
                request.conversationId(),
                request.birthProfileId(),
                request.message()
        );

        // Zero timeout: allow longer AI responses.
        SseEmitter emitter = new SseEmitter(0L);

        try {
            // Send conversation ID immediately.
            emitter.send(
                    SseEmitter.event()
                            .name("metadata")
                            .data(chatStream.conversationId().toString())
            );

        } catch (IOException exception) {
            emitter.completeWithError(exception);
            return emitter;
        }

        // Subscribe to Gemini's response stream.
        chatStream.chunks().subscribe(

                // Send each generated chunk immediately.
                chunk -> {
                    try {
                        emitter.send(
                                SseEmitter.event()
                                        .name("token")
                                        .data(chunk)
                        );

                    } catch (IOException exception) {
                        emitter.completeWithError(exception);
                    }
                },

                // Handle generation errors.
                error -> {
                    try {
                        emitter.send(
                                SseEmitter.event()
                                        .name("error")
                                        .data("AI response generation failed.")
                        );

                    } catch (IOException ignored) {
                        // Client may already have disconnected.
                    }

                    emitter.complete();
                },

                // Signal successful completion.
                () -> {
                    try {
                        emitter.send(
                                SseEmitter.event()
                                        .name("done")
                                        .data("complete")
                        );

                    } catch (IOException exception) {
                        emitter.completeWithError(exception);
                        return;
                    }

                    emitter.complete();
                }
        );

        return emitter;
    }

    // Get all conversations belonging to the authenticated user.
    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationSummary>> getConversations(
            @AuthenticationPrincipal Jwt jwt
    ) {
        User user = authenticatedUserService.getCurrentUser(jwt);

        return ResponseEntity.ok(
                chatPersistenceService.getConversationSummaries(user.getId())
        );
    }

    // Get one conversation, including its messages.
    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<ConversationDetail> getConversation(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        User user = authenticatedUserService.getCurrentUser(jwt);

        return ResponseEntity.ok(
                chatPersistenceService.getConversationDetail(
                        conversationId,
                        user.getId()
                )
        );
    }

    // Create a new empty conversation.
    @PostMapping("/conversations")
    public ResponseEntity<ConversationSummary> createConversation(
            @AuthenticationPrincipal Jwt jwt
    ) {
        User user = authenticatedUserService.getCurrentUser(jwt);

        var conversation =
                chatPersistenceService.createConversation(user);

        return ResponseEntity.ok(
                new ConversationSummary(
                        conversation.getId(),
                        conversation.getTitle(),
                        conversation.getCreatedAt(),
                        conversation.getUpdatedAt()
                )
        );
    }

    // Delete a conversation belonging to the authenticated user.
    @DeleteMapping("/conversations/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        User user = authenticatedUserService.getCurrentUser(jwt);

        var conversation = chatPersistenceService.getConversation(
                conversationId,
                user.getId()
        );

        chatPersistenceService.deleteConversation(conversation);

        return ResponseEntity.noContent().build();
    }
}