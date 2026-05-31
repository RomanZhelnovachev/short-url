package com.stackbridge.shortUrl.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

@ExceptionHandler(InvalidAliasException.class)
    public ResponseEntity<AppError> catchInvalidAliasException(InvalidAliasException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new AppError(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
}

@ExceptionHandler(UrlNotFoundException.class)
    public ResponseEntity<AppError> catchUrlNotFoundException(UrlNotFoundException e){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new AppError(HttpStatus.NOT_FOUND.value(), e.getMessage()));
}

@ExceptionHandler(UserLinkNotFoundException.class)
    public ResponseEntity<AppError> catchUserLinkNotFoundException(UserLinkNotFoundException e){
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new AppError(HttpStatus.NOT_FOUND.value(), e.getMessage()));
}
}
