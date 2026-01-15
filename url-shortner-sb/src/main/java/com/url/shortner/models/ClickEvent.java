package com.url.shortner.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(
    name = "click_event",
    indexes = {
        @Index(name = "idx_click_event_mapping_date", columnList = "url_mapping_id, click_date")
    }
)
public class ClickEvent {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "click_date", nullable = false)
  private LocalDateTime clickDate;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "url_mapping_id", nullable = false)
  private UrlMapping urlMapping;
}
