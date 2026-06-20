package com.stackbridge.shortUrl.repository;

import com.stackbridge.shortUrl.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {

    Optional<Url> findByOriginalUrl(String originalUrl);

    Optional<Url> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

}
