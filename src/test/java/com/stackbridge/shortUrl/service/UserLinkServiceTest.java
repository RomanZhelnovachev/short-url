package com.stackbridge.shortUrl.service;

import com.stackbridge.shortUrl.dto.request.CreateUserLinkRequest;
import com.stackbridge.shortUrl.dto.request.UpdateUserLinkRequest;
import com.stackbridge.shortUrl.dto.response.UserLinkDto;
import com.stackbridge.shortUrl.entity.Url;
import com.stackbridge.shortUrl.entity.UserLink;
import com.stackbridge.shortUrl.exception.InvalidAliasException;
import com.stackbridge.shortUrl.mapper.UserLinkMapper;
import com.stackbridge.shortUrl.repository.UserLinkRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserLinkServiceTest {

    private static final Long OWNER = 1L;
    private static final String URL = "www.test";
    private static final String ALIAS = "tEst";
    private static final String CODE = "code";
    private static final Long TTL = 540000L;
    private static final Instant TIME = Instant.parse("2026-05-29T00:00:00Z");
    private static final Instant EXPIRATION = Instant.parse("2026-06-29T00:00:00Z");

    private static final CreateUserLinkRequest CREATE_REQUEST = new CreateUserLinkRequest(URL, ALIAS, TTL);
    private static final UpdateUserLinkRequest UPDATE_REQUEST = new UpdateUserLinkRequest(URL, ALIAS);
    private static final Url LINK = new Url(OWNER, URL, CODE, TIME);
    private static final UserLinkDto DTO = new UserLinkDto(URL, CODE, ALIAS, TIME);
    private static final UserLink USER_LINK = new UserLink(10L, OWNER, LINK, ALIAS, EXPIRATION, TIME, null);
    private static final UserLink USER_LINK_NOT_ALIAS = new UserLink(10L, OWNER, LINK, null, EXPIRATION, TIME, null);

    @Mock
    private UserLinkRepository repository;

    @Mock
    private UrlService urlService;

    @Mock
    private UserLinkMapper mapper;

    @InjectMocks
    UserLinkService service;

    @Test
    @DisplayName("Успешное сохранение пользовательской ссылки")
    void successCreateUserLink() {
        when(urlService.createUrl(URL)).thenReturn(LINK);
        when(repository.existsByOwnerIdAndAliasIgnoreCase(OWNER, ALIAS)).thenReturn(false);
        when(urlService.existsByShortCode(ALIAS)).thenReturn(false);
        when(mapper.toDto(any(UserLink.class))).thenReturn(DTO);
        UserLinkDto result = service.createUserLink(OWNER, CREATE_REQUEST);
        verify(repository).save(any(UserLink.class));
        assertEquals(URL, result.originalUrl());
        assertEquals(CODE, result.shortCode());
        assertEquals(ALIAS, result.alias());

    }

    @Test
    @DisplayName("Пользователь пытается сохранить ссылку с alias, который уже занят у этого пользователя - выбрасывается исключение")
    void createUserLinkButAliasAlreadyExists(){
        when(urlService.createUrl(URL)).thenReturn(LINK);
        when(repository.existsByOwnerIdAndAliasIgnoreCase(OWNER, ALIAS)).thenReturn(true);
        assertThrows(InvalidAliasException.class, ()-> service.createUserLink(OWNER, CREATE_REQUEST));
    }

    @Test
    @DisplayName("Alias совпадает с shortCode в БД")
    void createUserLinkButAliasEqualShortCode(){
        when(urlService.createUrl(URL)).thenReturn(LINK);
        when(urlService.existsByShortCode(ALIAS)).thenReturn(true);
        assertThrows(InvalidAliasException.class, ()-> service.createUserLink(OWNER, CREATE_REQUEST));
    }

    @Test
    @DisplayName("Вернулся правильный Url, если пользователь ввёл валидный alias")
    void successGetOriginalUrlByInputIsValidAlias() {
        when(repository.findByOwnerIdAndAliasIgnoreCase(OWNER, ALIAS)).thenReturn(Optional.of(USER_LINK));
        String result = service.getOriginalUrlByInput(OWNER, ALIAS);
        assertEquals(URL, result);
    }

    @Test
    @DisplayName("Вернулся правильный Url, если пользователь ввёл валидный shortCode")
    void successGetOriginalUrlByInputIsValidShortCode() {
        when(repository.findByOwnerIdAndAliasIgnoreCase(OWNER, CODE)).thenReturn(Optional.empty());
        when(urlService.getUrlByShortCode(CODE)).thenReturn(URL);
        String result = service.getOriginalUrlByInput(OWNER, CODE);
        assertEquals(URL, result);
    }

    @Test
    @DisplayName("Alias успешно назначен")
    void successAddAlias() {
        when(repository.existsByOwnerIdAndAliasIgnoreCase(OWNER, ALIAS)).thenReturn(false);
        when(urlService.existsByShortCode(ALIAS)).thenReturn(false);
        when(urlService.getUrlByOriginalUrl(URL)).thenReturn(LINK);
        when(repository.findByOwnerIdAndUrl(OWNER, LINK)).thenReturn(Optional.of(USER_LINK_NOT_ALIAS));
        when(mapper.toDto(USER_LINK_NOT_ALIAS)).thenReturn(DTO);
        UserLinkDto result = service.addAlias(OWNER, UPDATE_REQUEST);
        assertEquals(ALIAS, result.alias());
    }

    @Test
    @DisplayName("Alias уже используется данным пользователем")
    void addAliasAlreadyExists() {
        when(repository.existsByOwnerIdAndAliasIgnoreCase(OWNER, ALIAS)).thenReturn(true);
        assertThrows(InvalidAliasException.class, () -> service.addAlias(OWNER, UPDATE_REQUEST));
    }
}