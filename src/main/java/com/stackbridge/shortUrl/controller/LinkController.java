package com.stackbridge.shortUrl.controller;

import com.stackbridge.shortUrl.dto.request.CreateUserLinkRequest;
import com.stackbridge.shortUrl.dto.request.UpdateUserLinkRequest;
import com.stackbridge.shortUrl.dto.response.UserLinkDto;
import com.stackbridge.shortUrl.service.UserLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/links")
@RequiredArgsConstructor
public class LinkController {

    private final UserLinkService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserLinkDto create(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody CreateUserLinkRequest request) {
        return service.createUserLink(userId, request);
    }

    @GetMapping("/{alias}")
    public ResponseEntity<Void> redirectAlias(@RequestHeader("X-User-Id") Long userId, @PathVariable String alias) {
        String originalUrl = service.getOriginalUrlByInput(userId, alias);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @PutMapping
    public UserLinkDto addAlias(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody UpdateUserLinkRequest request) {
        return service.addAlias(userId, request);
    }
}