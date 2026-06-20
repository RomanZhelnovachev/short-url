package com.stackbridge.shortUrl.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateUserLinkRequest(

        @NotNull
        @NotBlank
        String originalUrl,

        @NotNull
        @NotBlank
        String alias
) {
}
