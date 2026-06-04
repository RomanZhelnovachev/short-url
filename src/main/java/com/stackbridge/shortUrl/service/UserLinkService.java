package com.stackbridge.shortUrl.service;

import com.stackbridge.shortUrl.dto.request.CreateUserLinkRequest;
import com.stackbridge.shortUrl.dto.request.UpdateUserLinkRequest;
import com.stackbridge.shortUrl.dto.response.UserLinkDto;
import com.stackbridge.shortUrl.entity.Url;
import com.stackbridge.shortUrl.entity.UserLink;
import com.stackbridge.shortUrl.exception.InvalidAliasException;
import com.stackbridge.shortUrl.exception.LinkExpiredException;
import com.stackbridge.shortUrl.exception.UserLinkNotFoundException;
import com.stackbridge.shortUrl.mapper.UserLinkMapper;
import com.stackbridge.shortUrl.repository.UserLinkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserLinkService {

    private final UserLinkRepository repository;
    private final UrlService service;
    private final UserLinkMapper mapper;

    @Transactional
    public UserLinkDto createUserLink(Long userId, CreateUserLinkRequest request) {
        Url url = service.createUrl(request.originalUrl());
        String alias = request.alias();
        if(alias != null && (repository.existsByOwnerIdAndAliasIgnoreCase(userId, alias) || service.existsByShortCode(alias))){
            log.error("{} - некорректный alias", alias);
            throw new InvalidAliasException(alias);
        }
        alias = alias == null ? null : alias.toLowerCase(Locale.ROOT);
        Long ttlMillis = request.ttlMillis();
        Instant now = Instant.now();
        Instant expiresAt = ttlMillis == null ? null : now.plusMillis(ttlMillis);
        UserLink userLink = UserLink.builder()
                .ownerId(userId)
                .url(url)
                .alias(alias)
                .expiresAt(expiresAt)
                .build();
        repository.save(userLink);
        log.info("Пользовательская ссылка с ID {} успешно сохранена", userLink.getId());
        return mapper.toDto(userLink);
    }

    @Transactional(readOnly = true)
    public String getOriginalUrlByInput(Long currentUserId, String input){
        UserLink userLink = repository.findByOwnerIdAndAliasIgnoreCase(currentUserId, input).orElse(null);
        if(userLink != null){
            Instant expiresAt = userLink.getExpiresAt();
            if (expiresAt != null && expiresAt.isBefore(Instant.now())) {
                throw new LinkExpiredException("Срок действия ссылки истёк");
            }
            log.info("Получили ссылку по alias {}", input);
            return userLink.getUrl().getOriginalUrl();
        }
        return service.getUrlByShortCode(input);
    }

    @Transactional
    public UserLinkDto addAlias(Long userId, UpdateUserLinkRequest request){
        String alias = request.alias();
        if(repository.existsByOwnerIdAndAliasIgnoreCase(userId, alias) || service.existsByShortCode(alias)){
            log.error("{} - невалидный alias", alias);
            throw new InvalidAliasException(alias);
        }
        String originalUrl = request.originalUrl();
        Url url = service.getUrlByOriginalUrl(originalUrl);
        UserLink userLink = repository.findByOwnerIdAndUrl(userId, url).orElseThrow(()-> new UserLinkNotFoundException("Пользовательская ссылка не найдена"));
        userLink.setAlias(alias);
        log.info("Alias - {} успешно добавлена к ссылке {}", alias, originalUrl);
        return mapper.toDto(userLink);
    }
}
