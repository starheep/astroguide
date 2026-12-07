package com.astroguide.backend.ai.dto;

import java.time.Instant;
import java.util.List;

public record ConversationDetail(
        Long id,
        String title,
        Instant createdAt,
        Instant updatedAt,
        List<ChatMessageResponse> messages
) {}
