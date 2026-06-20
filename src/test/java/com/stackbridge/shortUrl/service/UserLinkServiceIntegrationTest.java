package com.stackbridge.shortUrl.service;

import com.stackbridge.shortUrl.AbstractIntegrationTest;
import com.stackbridge.shortUrl.dto.request.CreateUserLinkRequest;
import com.stackbridge.shortUrl.dto.request.UpdateUserLinkRequest;
import com.stackbridge.shortUrl.dto.response.UserLinkDto;
import com.stackbridge.shortUrl.entity.UserLink;
import com.stackbridge.shortUrl.exception.InvalidAliasException;
import com.stackbridge.shortUrl.mapper.UserLinkMapper;
import com.stackbridge.shortUrl.repository.UserLinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class UserLinkServiceIntegrationTest extends AbstractIntegrationTest {

    private static final String URL = "www.test";
    private static final String SAVED_URL = "www.savedTest";
    private static final String ALIAS = "teSt";
    private static final String SAVED_ALIAS = "SAVEteSt";
    private static final Long OWNER = 1L;
    private static final CreateUserLinkRequest CREATE_REQUEST = new CreateUserLinkRequest(URL, ALIAS, null);
    private static final UpdateUserLinkRequest UPDATE_REQUEST = new UpdateUserLinkRequest(SAVED_URL, ALIAS);

    @Autowired
    private UserLinkRepository repository;

    @Autowired
    private UrlService urlService;

    @Autowired
    private UserLinkMapper mapper;

    @Autowired
    private UserLinkService service;

    @BeforeEach
    void setUp(){
        repository.deleteAll();
        repository.save(UserLink.builder()
                        .ownerId(OWNER)
                        .url(urlService.createUrl(SAVED_URL))
                        .alias(SAVED_ALIAS)
                        .expiresAt(null)
                .build());
    }

    @Test
    @DisplayName("Успешное создание пользовательской ссылки")
    void successCreateUserLink(){
        UserLinkDto result = service.createUserLink(OWNER, CREATE_REQUEST);
        assertEquals(URL, result.originalUrl());
        assertEquals(ALIAS.toLowerCase(Locale.ROOT), result.alias());
        assertNull(result.expiresAt());
    }

    @Test
    @DisplayName("Попытка создать пользовательскую ссылку с существующим alias")
    void createUserLinkWithAliasAlreadyExists(){
        CreateUserLinkRequest request = new CreateUserLinkRequest(URL, SAVED_ALIAS, null);
        assertThrows(InvalidAliasException.class, ()-> service.createUserLink(OWNER, request));
    }

    @Test
    @DisplayName("Успешное получение URL по alias")
    void successGetOriginalUrlByInputIsAlias(){
        String result = service.getOriginalUrlByInput(OWNER, SAVED_ALIAS);
        assertEquals(SAVED_URL, result);
    }

    @Test
    @DisplayName("Успешное получение URL по shortCode")
    void successGetOriginalUrlByInputIsShortCode(){
        UserLink saved = repository.findByOwnerIdAndAliasIgnoreCase(OWNER, SAVED_ALIAS).get();
        String shortCode = saved.getUrl().getShortCode();
        String result = service.getOriginalUrlByInput(OWNER, shortCode);
        assertEquals(SAVED_URL, result);
    }

    @Test
    @DisplayName("Добавление корректного alias")
    void successAddAlias(){
        UserLinkDto result = service.addAlias(OWNER, UPDATE_REQUEST);
        assertEquals(ALIAS, result.alias());
    }
}
