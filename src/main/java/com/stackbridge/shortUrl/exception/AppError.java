package com.stackbridge.shortUrl.exception;

public record AppError(

        int statusCode,

        String message
) {
}
