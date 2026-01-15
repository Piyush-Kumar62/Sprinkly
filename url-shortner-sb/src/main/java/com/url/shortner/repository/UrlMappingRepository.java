package com.url.shortner.repository;

import com.url.shortner.models.UrlMapping;
import com.url.shortner.models.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

  Optional<UrlMapping> findByShortUrl(String shortUrl);

  List<UrlMapping> findByUser(User user);

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("update UrlMapping u set u.clickCount = u.clickCount + 1 where u.id = :id")
  int incrementClickCount(@Param("id") Long id);
}
