package com.url.shortner.service;

import java.net.URI;

public final class UrlValidator {

  private UrlValidator() {
  }

  public static void validateHttpUrl(String url) {
    if (url == null || url.isBlank()) {
      throw new IllegalArgumentException("originalUrl is required");
    }

    URI uri;
    try {
      uri = URI.create(url.trim());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("originalUrl is not a valid URI");
    }

    String scheme = uri.getScheme();
    if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
      throw new IllegalArgumentException("originalUrl must use http or https");
    }

    if (uri.getHost() == null || uri.getHost().isBlank()) {
      throw new IllegalArgumentException("originalUrl must include a host");
    }
  }
}

