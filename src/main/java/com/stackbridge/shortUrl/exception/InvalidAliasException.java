package com.stackbridge.shortUrl.exception;

public class InvalidAliasException extends RuntimeException {
    public InvalidAliasException(String alias) {
        super("Некорректный alias " + alias);
    }
}
