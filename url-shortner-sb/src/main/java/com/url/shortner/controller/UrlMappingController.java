package com.url.shortner.controller;

import com.url.shortner.dtos.ClickEventDTO;
import com.url.shortner.dtos.CreateShortUrlRequest;
import com.url.shortner.dtos.UrlMappingDTO;
import com.url.shortner.models.User;
import com.url.shortner.service.UrlMappingService;
import com.url.shortner.service.UserService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/urls")
@AllArgsConstructor
public class UrlMappingController {

  private UrlMappingService urlMappingService;
  private UserService userService;

  @PostMapping("/shorten")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<UrlMappingDTO> createShortUrl(
      @Valid @RequestBody CreateShortUrlRequest request,
      Principal principal) {
    User user = userService.findByUsername(principal.getName());
    UrlMappingDTO urlMappingDTO = urlMappingService.createShortUrl(request.getOriginalUrl(), user);
    return ResponseEntity.status(HttpStatus.CREATED).body(urlMappingDTO);

  }

  @GetMapping("/myurls")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<List<UrlMappingDTO>> getUserUrls(Principal principal) {
    User user = userService.findByUsername(principal.getName());
    List<UrlMappingDTO> urls = urlMappingService.getUrlsByUser(user);
    return ResponseEntity.ok(urls);
  }

  @GetMapping("/analytics/{shortUrl}")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<List<ClickEventDTO>> getUrlAnalytics(@PathVariable String shortUrl,
      @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
      @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
    List<ClickEventDTO> clickEventDTOS = urlMappingService.getClickEventByDate(shortUrl, startDate,
        endDate);
    return ResponseEntity.ok(clickEventDTOS);
  }

  @GetMapping("/totalClicks")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<Map<LocalDate, Long>> getTotalCLicksByDate(Principal principal,
      @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

    User user = userService.findByUsername(principal.getName());
    Map<LocalDate, Long> totalClicks = urlMappingService.getTotalClicksByUserAndDate(
        user, startDate,
        endDate);
    return ResponseEntity.ok(totalClicks);
  }
}
