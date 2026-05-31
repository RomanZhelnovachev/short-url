package com.stackbridge.shortUrl.repository;

import com.stackbridge.shortUrl.entity.Url;
import com.stackbridge.shortUrl.entity.UserLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserLinkRepository extends JpaRepository<UserLink, Long> {

    boolean existsByOwnerIdAndAliasIgnoreCase(Long ownerId, String alias);

    Optional<UserLink> findByOwnerIdAndAliasIgnoreCase(Long ownerId, String alias);

    Optional<UserLink> findByOwnerIdAndUrl(Long ownerId, Url url);

}
