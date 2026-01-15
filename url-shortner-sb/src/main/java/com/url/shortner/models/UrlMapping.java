package com.url.shortner.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
    name = "url_mapping",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_url_mapping_short_url", columnNames = "short_url")
    },
    indexes = {
        @Index(name = "idx_url_mapping_short_url", columnList = "short_url"),
        @Index(name = "idx_url_mapping_user_id", columnList = "user_id")
    }
)
public class UrlMapping {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 2048)
  private String originalUrl;

  @Column(name = "short_url", nullable = false, length = 16)
  private String shortUrl;

  @Column(nullable = false)
  private long clickCount = 0;

  @Column(nullable = false)
  private LocalDateTime createdDate;

  @Version
  private long version;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @OneToMany(mappedBy = "urlMapping", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<ClickEvent> clickEvents;

}
