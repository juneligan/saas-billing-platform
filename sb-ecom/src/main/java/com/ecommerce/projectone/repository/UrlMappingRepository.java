package com.ecommerce.projectone.repository;

import com.ecommerce.projectone.domain.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface UrlMappingRepository extends JpaRepository<UrlMapping, Integer> {
    boolean existsByOriginalUrl(String originalUrl);
    boolean existsByOriginalUrlAndIdNot(String originalUrl, Integer id);
    boolean existsByShortUrl(String shortUrl);
    boolean existsByShortUrlAndIdNot(String shortUrl, Integer id);
}
