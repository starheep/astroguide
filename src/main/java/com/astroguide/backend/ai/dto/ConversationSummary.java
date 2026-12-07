package com.astroguide.backend.ai.dto;

import java.time.Instant;

public record ConversationSummary(
        Long id,
        String title,
        Instant createdAt,
        Instant updatedAt
) {}