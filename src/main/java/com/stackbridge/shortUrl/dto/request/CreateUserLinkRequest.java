package com.stackbridge.shortUrl.dto.request;

public record CreateUserLinkRequest(

        String originalUrl,

        String alias,

        Long ttlMillis
) {
}
