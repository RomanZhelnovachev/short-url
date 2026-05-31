package com.stackbridge.shortUrl.mapper;

import com.stackbridge.shortUrl.dto.response.UserLinkDto;
import com.stackbridge.shortUrl.entity.Url;
import com.stackbridge.shortUrl.entity.UserLink;
import org.springframework.stereotype.Component;

@Component
public class UserLinkMapper implements Mapper<UserLink, UserLinkDto> {

    @Override
    public UserLinkDto toDto(UserLink userLink) {
        Url url = userLink.getUrl();
        return new UserLinkDto(url.getOriginalUrl(), url.getShortCode(),
                userLink.getAlias(),
                userLink.getExpiresAt());
    }
}
