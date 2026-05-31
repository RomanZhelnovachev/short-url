package com.stackbridge.shortUrl.controller;

import com.stackbridge.shortUrl.dto.response.UserLinkDto;
import com.stackbridge.shortUrl.exception.InvalidAliasException;
import com.stackbridge.shortUrl.exception.UrlNotFoundException;
import com.stackbridge.shortUrl.service.UserLinkService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LinkController.class)
public class LinkControllerTest {

    private static final String REQUEST = "/api/links";
    private static final String URL = "https://test.com";
    private static final String CODE = "testCode";
    private static final String ALIAS = "test";
    private static final Long OWNER = 1L;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserLinkService service;

    @Test
    @DisplayName("Успешное создание ссылки - 201")
    void successCreateUserLink()throws Exception {
        UserLinkDto dto = new UserLinkDto(URL, CODE, ALIAS, null);
        when(service.createUserLink(anyLong(), any())).thenReturn(dto);
        mockMvc.perform(post(REQUEST)
                        .header("X-User-Id", OWNER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "originalUrl":"https://test.com",
                          "alias":"test",
                          "ttlMillis": null
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").value(CODE))
                .andExpect(jsonPath("$.alias").value(ALIAS));
    }

    @Test
    @DisplayName("При некорректном alias - 400")
    void badRequestCreateUserLink()throws Exception {
       when(service.createUserLink(anyLong(), any())).thenThrow(InvalidAliasException.class);
        mockMvc.perform(post(REQUEST)
                        .header("X-User-Id", OWNER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "originalUrl":"https://test.com";
                          "alias":"test";
                          "ttlMillis": null
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Успешный редирект")
    void successRedirect()throws Exception {
        when(service.getOriginalUrlByInput(OWNER, ALIAS)).thenReturn(URL);
        mockMvc.perform(get(REQUEST + "/" + ALIAS)
                        .header("X-User-Id", OWNER))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://test.com"));
    }

    @Test
    @DisplayName("Ссылка не найдена по input - 404")
    void redirectNotFound()throws Exception {
        when(service.getOriginalUrlByInput(OWNER, ALIAS)).thenThrow(UrlNotFoundException.class);
        mockMvc.perform(get(REQUEST + "/" + ALIAS)
                .header("X-User-Id", OWNER))
                .andExpect(status().isNotFound());
    }
}
