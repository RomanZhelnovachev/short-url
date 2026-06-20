package com.stackbridge.shortUrl.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateUserLinkRequest(

        @NotBlank(message = "URL не должен быть пустым")
        @Pattern(regexp = "^(https?://).+", message = "Некорректный URL")
        String originalUrl,

        String alias,

        Long ttlMillis
) {
}
