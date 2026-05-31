package com.stackbridge.shortUrl.mapper;

import com.stackbridge.shortUrl.dto.response.UrlDto;
import com.stackbridge.shortUrl.entity.Url;
import org.springframework.stereotype.Component;

@Component
public class UrlMapper implements Mapper<Url, UrlDto>{
    @Override
    public UrlDto toDto(Url url) {
        return new UrlDto(url.getOriginalUrl(),
                url.getShortCode());
    }
}
