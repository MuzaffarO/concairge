package com.example.concairge.scraper.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "scraped_apartment_imports", indexes = {
        @Index(name = "idx_scrape_external", columnList = "external_source,external_id"),
        @Index(name = "idx_scrape_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScrapedApartmentImport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_source", nullable = false, length = 100)
    private String externalSource;

    @Column(name = "external_id", nullable = false, length = 200)
    private String externalId;

    @Column(name = "raw_payload", columnDefinition = "TEXT", nullable = false)
    private String rawPayload;

    @Enumerated(EnumType.STRING)
    @Column(name = "import_status", nullable = false, length = 50)
    private ImportStatus importStatus;

    @Column(name = "imported_apartment_id")
    private Long importedApartmentId;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum ImportStatus {
        PENDING,
        IMPORTED,
        DUPLICATE,
        FAILED
    }
}
