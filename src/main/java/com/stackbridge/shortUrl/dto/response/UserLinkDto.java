package com.stackbridge.shortUrl.dto.response;

import java.time.Instant;

public record UserLinkDto(

        String originalUrl,
        String shortCode,
        String alias,
        Instant expiresAt
) {
}
