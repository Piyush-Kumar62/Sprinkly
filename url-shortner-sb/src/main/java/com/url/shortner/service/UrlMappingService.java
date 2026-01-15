package com.url.shortner.service;


import com.url.shortner.dtos.ClickEventDTO;
import com.url.shortner.dtos.UrlMappingDTO;
import com.url.shortner.exceptions.NotFoundException;
import com.url.shortner.models.ClickEvent;
import com.url.shortner.models.UrlMapping;
import com.url.shortner.models.User;
import com.url.shortner.repository.ClickEventRepository;
import com.url.shortner.repository.UrlMappingRepository;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class UrlMappingService {

  private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
  private static final int SHORT_CODE_LEN = 8;
  private static final int MAX_GENERATION_ATTEMPTS = 10;

  private final SecureRandom secureRandom = new SecureRandom();

  private UrlMappingRepository urlMappingRepository;
  private ClickEventRepository clickEventRepository;

  @Transactional
  public UrlMappingDTO createShortUrl(String originalUrl, User user) {
    UrlValidator.validateHttpUrl(originalUrl);

    for (int attempt = 1; attempt <= MAX_GENERATION_ATTEMPTS; attempt++) {
      String shortUrl = generateShortUrl();

      UrlMapping urlMapping = new UrlMapping();
      urlMapping.setOriginalUrl(originalUrl.trim());
      urlMapping.setShortUrl(shortUrl);
      urlMapping.setUser(user);
      urlMapping.setCreatedDate(LocalDateTime.now());

      try {
        UrlMapping saved = urlMappingRepository.saveAndFlush(urlMapping);
        return convertToDto(saved);
      } catch (DataIntegrityViolationException e) {
        // Likely shortUrl unique constraint collision; retry.
        if (attempt == MAX_GENERATION_ATTEMPTS) {
          throw e;
        }
      }
    }

    throw new IllegalStateException("Failed to generate a unique short URL");
  }

  private UrlMappingDTO convertToDto(UrlMapping urlMapping) {
    UrlMappingDTO urlMappingDTO = new UrlMappingDTO();
    urlMappingDTO.setId(urlMapping.getId());
    urlMappingDTO.setOriginalUrl(urlMapping.getOriginalUrl());
    urlMappingDTO.setShortUrl(urlMapping.getShortUrl());
    urlMappingDTO.setClickCount((int) Math.min(Integer.MAX_VALUE, urlMapping.getClickCount()));
    urlMappingDTO.setCreatedDate(urlMapping.getCreatedDate());
    urlMappingDTO.setUsername(urlMapping.getUser().getUsername());
    return urlMappingDTO;

  }

  private String generateShortUrl() {
    StringBuilder shortUrl = new StringBuilder(SHORT_CODE_LEN);
    for (int i = 0; i < SHORT_CODE_LEN; i++) {
      shortUrl.append(CHARACTERS.charAt(secureRandom.nextInt(CHARACTERS.length())));
    }
    return shortUrl.toString();
  }

  @Transactional(readOnly = true)
  public List<UrlMappingDTO> getUrlsByUser(User user) {
    return urlMappingRepository.findByUser(user).stream()
        .map(this::convertToDto)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<ClickEventDTO> getClickEventByDate(String shortUrl, LocalDateTime start,
      LocalDateTime end) {
    UrlMapping urlMapping = urlMappingRepository.findByShortUrl(shortUrl)
        .orElseThrow(() -> new NotFoundException("Short URL not found"));

    return clickEventRepository.findByUrlMappingAndClickDateBetween(urlMapping, start, end)
        .stream()
        .collect(Collectors.groupingBy(click -> click.getClickDate().toLocalDate(),
            Collectors.counting()))
        .entrySet()
        .stream()
        .map(entry -> {
          ClickEventDTO clickEventDTO = new ClickEventDTO();
          clickEventDTO.setClickDate(entry.getKey());
          clickEventDTO.setCount(entry.getValue());
          return clickEventDTO;
        })
        .collect(Collectors.toList());
  }


  @Transactional(readOnly = true)
  public Map<LocalDate, Long> getTotalClicksByUserAndDate(User user, LocalDate start,
      LocalDate end) {
    List<UrlMapping> urlMappings = urlMappingRepository.findByUser(user);
    if (urlMappings.isEmpty()) {
      return Collections.emptyMap();
    }

    List<ClickEvent> clickEvents = clickEventRepository.findByUrlMappingInAndClickDateBetween(
        urlMappings, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
    return clickEvents.stream()
        .collect(Collectors.groupingBy(click -> click.getClickDate().toLocalDate(),
            Collectors.counting()));
  }

  @Transactional
  public UrlMapping getOriginalUrl(String shortUrl) {
    UrlMapping urlMapping = urlMappingRepository.findByShortUrl(shortUrl)
        .orElse(null);

    if (urlMapping == null) {
      return null;
    }

    // Atomic increment (avoids lost updates under concurrency).
    urlMappingRepository.incrementClickCount(urlMapping.getId());

    // Record Click Event
    ClickEvent clickEvent = new ClickEvent();
    clickEvent.setClickDate(LocalDateTime.now());
    clickEvent.setUrlMapping(urlMapping);
    clickEventRepository.save(clickEvent);

    return urlMapping;
  }
}
