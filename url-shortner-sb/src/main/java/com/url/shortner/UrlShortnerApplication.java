package com.url.shortner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UrlShortnerApplication {

  private static final Logger log = LoggerFactory.getLogger(UrlShortnerApplication.class);

  public static void main(String[] args) {
    SpringApplication.run(UrlShortnerApplication.class, args);
    log.info("URL Shortener Service is running...");
  }

}
