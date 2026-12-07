package com.astroguide.backend.ai.dto;

import java.time.Instant;

public record ChatMessageResponse(
        Long id,
        String role,
        String content,
        Instant createdAt
) {}
