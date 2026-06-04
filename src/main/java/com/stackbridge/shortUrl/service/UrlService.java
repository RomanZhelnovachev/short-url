package com.stackbridge.shortUrl.service;

import com.stackbridge.shortUrl.entity.Url;
import com.stackbridge.shortUrl.exception.ShortCodeGenerateException;
import com.stackbridge.shortUrl.exception.UrlNotFoundException;
import com.stackbridge.shortUrl.repository.UrlRepository;
import com.stackbridge.shortUrl.util.ShortCodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;


@Service
@RequiredArgsConstructor
@Slf4j
public class UrlService {

    private static final int MAX_ATTEMPTS = 10;

    private final UrlRepository repository;
    private final ShortCodeGenerator generator;

    @Transactional
    public Url createUrl(String originalUrl) {
        Optional<Url> existUrl = repository.findByOriginalUrl(originalUrl);
        if (existUrl.isPresent()) {
            log.info("Используется существующий URL {}", originalUrl);
            return existUrl.get();
        }
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            String shortCode = generator.generate();
            if (!repository.existsByShortCode(shortCode)) {
                Url url = Url.builder()
                        .originalUrl(originalUrl)
                        .shortCode(shortCode)
                        .build();
                return repository.save(url);
            }
        }
        throw new ShortCodeGenerateException("Не удалось сгенерировать уникальный shortCode");
    }

    @Transactional(readOnly = true)
    public String getUrlByShortCode(String shortCode){
        Url url = repository.findByShortCode(shortCode).orElseThrow(()-> new UrlNotFoundException("Ссылка не найдена"));
        log.info("Получена ссылка по short code {}", shortCode);
        return url.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public boolean existsByShortCode(String shortCode){
        return repository.existsByShortCode(shortCode);
    }

    @Transactional(readOnly = true)
    public Url getUrlByOriginalUrl(String originalUrl){
        return repository.findByOriginalUrl(originalUrl).orElseThrow(()-> new UrlNotFoundException("Url " + originalUrl + " не найден в базе"));
    }
}
