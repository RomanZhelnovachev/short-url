package com.stackbridge.shortUrl.service;

import com.stackbridge.shortUrl.AbstractIntegrationTest;
import com.stackbridge.shortUrl.entity.Url;
import com.stackbridge.shortUrl.exception.UrlNotFoundException;
import com.stackbridge.shortUrl.repository.UrlRepository;
import com.stackbridge.shortUrl.util.ShortCodeGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Transactional
class UrlServiceIntegrationTest extends AbstractIntegrationTest {

    private static final String URL = "www.test";
    private static final String SAVED_URL = "www.saved_test";
    private static final String SAVED_CODE = "123jhg3";

    @Autowired
    private UrlRepository repository;

    @Autowired
    private ShortCodeGenerator generator;

    @Autowired
    private UrlService service;

    @BeforeEach
    void setUp(){
        repository.deleteAll();
        repository.save(Url.builder()
                .originalUrl(SAVED_URL)
                .shortCode(SAVED_CODE)
                .build());

    }

   @Test
   @DisplayName("Успешное создание ссылки")
   void createUrlTest(){
       Url result = service.createUrl(URL);
       assertEquals(URL, result.getOriginalUrl());
   }

   @Test
   @DisplayName("Попытка сохранить ссылку, которая уже есть в базе")
   void createUrlIsExist(){
        Url result = service.createUrl(SAVED_URL);
        assertEquals(SAVED_CODE, result.getShortCode());
   }

   @Test
   @DisplayName("Успешное получение ссылки по shortCode")
   void successGetUrlByShortCodeTest(){
        String result = service.getUrlByShortCode(SAVED_CODE);
        assertEquals(SAVED_URL, result);
   }

    @Test
    @DisplayName("Ссылка не найдена по shortCode")
    void getUrlByShortCodeNotFoundTest(){
        assertThrows(UrlNotFoundException.class, ()-> service.getUrlByShortCode("bad2345"));
    }

    @Test
    @DisplayName("Успешное получение ссылки по url")
    void successGetUrlByOriginalUrlTest(){
        Url result = service.getUrlByOriginalUrl(SAVED_URL);
        assertEquals(SAVED_URL, result.getOriginalUrl());
        assertEquals(SAVED_CODE, result.getShortCode());
    }

    @Test
    @DisplayName("Ссылка не найдена по url")
    void getUrlByOriginalUrlNotFoundTest(){
        assertThrows(UrlNotFoundException.class, ()-> service.getUrlByOriginalUrl(URL));
    }
}
