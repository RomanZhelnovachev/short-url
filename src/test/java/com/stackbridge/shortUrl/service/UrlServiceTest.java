package com.stackbridge.shortUrl.service;

import com.stackbridge.shortUrl.entity.Url;
import com.stackbridge.shortUrl.exception.UrlNotFoundException;
import com.stackbridge.shortUrl.repository.UrlRepository;
import com.stackbridge.shortUrl.util.ShortCodeGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    private static final String URL = "www.test";
    private static final String CODE = "test";
    private static final Instant TIME = Instant.parse("2026-05-29T00:00:00Z");
    private static final Url EXISTING_URL = new Url(1L, URL, CODE, TIME);

    @Mock
    private UrlRepository repository;

    @Mock
    private ShortCodeGenerator generator;

    @InjectMocks
    private UrlService service;

    @Test
    @DisplayName("Успешное сохранение ссылки в БД")
    void successCreateUrlTest() {
        when(repository.findByOriginalUrl(URL)).thenReturn(Optional.empty());
        when(generator.generate()).thenReturn(CODE);
        Url result = service.createUrl(URL);
        verify(generator).generate();
        verify(repository).save(any(Url.class));
        assertEquals(CODE, result.getShortCode());
        assertEquals(URL, result.getOriginalUrl());
    }

    @Test
    @DisplayName("Если в БД уже есть URL, то возвращается существующий, а новый не создаётся")
    void createUrlWhenUrlExistsTest(){
        when(repository.findByOriginalUrl(URL)).thenReturn(Optional.of(EXISTING_URL));
        Url result = service.createUrl(URL);
        verify(repository, never()).save(any(Url.class));
        assertEquals(CODE, result.getShortCode());
        assertEquals(URL, result.getOriginalUrl());
    }

    @Test
    @DisplayName("Успешное получение ссылки по shortCode")
    void successGetUrlByShortCode() {
        when(repository.findByShortCode(CODE)).thenReturn(Optional.of(EXISTING_URL));
        String result = service.getUrlByShortCode(CODE);
        assertEquals(URL, result);
    }

    @Test
    @DisplayName("Ссылка по shortCode не найдена - выбрасывается исключение")
    void getUrlByShortCodeWhenNotFound() {
        when(repository.findByShortCode(CODE)).thenReturn(Optional.empty());
        assertThrows(UrlNotFoundException.class, ()-> service.getUrlByShortCode(CODE));
    }

    @Test
    @DisplayName("Ссылка успешно найдена по URL")
    void successGetUrlByOriginalUrl() {
        when(repository.findByOriginalUrl(URL)).thenReturn(Optional.of(EXISTING_URL));
        Url result = service.getUrlByOriginalUrl(URL);
        assertEquals(1L, result.getId());
        assertEquals(URL, result.getOriginalUrl());
        assertEquals(CODE, result.getShortCode());
    }

    @Test
    @DisplayName("Ссылка по URL не найдена - выбрасывается исключение")
    void getUrlByOriginalUrlWhenNotFound() {
        when(repository.findByOriginalUrl(URL)).thenReturn(Optional.empty());
        assertThrows(UrlNotFoundException.class, ()-> service.getUrlByOriginalUrl(URL));
    }
}