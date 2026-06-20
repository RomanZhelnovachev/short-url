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

    @ExceptionHandler(LinkExpiredException.class)
    public ResponseEntity<AppError> catchLinkExpiredException(LinkExpiredException e) {
        return ResponseEntity.status(HttpStatus.GONE)
                .body(new AppError(HttpStatus.GONE.value(), e.getMessage()));
    }

    @ExceptionHandler(ShortCodeGenerateException.class)
    public ResponseEntity<AppError> catchShortCodeGenerateException(ShortCodeGenerateException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new AppError(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage()));
    }
}
