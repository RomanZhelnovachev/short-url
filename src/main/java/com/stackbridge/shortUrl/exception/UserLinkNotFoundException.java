package com.stackbridge.shortUrl.exception;

public class UserLinkNotFoundException extends RuntimeException {
    public UserLinkNotFoundException(String message) {
        super(message);
    }
}
