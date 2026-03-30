package com.example.concairge.scraper.service;

import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.common.constants.ApartmentStatus;
import com.example.concairge.common.constants.SourceType;
import com.example.concairge.scraper.client.ScraperClient;
import com.example.concairge.scraper.dto.ScrapedApartmentDto;
import com.example.concairge.scraper.dto.ScraperImportRequest;
import com.example.concairge.scraper.dto.ScraperImportResponse;
import com.example.concairge.scraper.entity.ScrapedApartmentImport;
import com.example.concairge.scraper.repository.ScrapedApartmentImportRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScraperService {

    private final ScraperClient scraperClient;
    private final ScrapedApartmentImportRepository importRepository;
    private final ApartmentRepository apartmentRepository;
    private final DeduplicationService deduplicationService;
    private final ObjectMapper objectMapper;

    @Transactional
    public ScraperImportResponse triggerImport(ScraperImportRequest request, Long adminUserId) {
        log.info("Triggering import from source: {} URL: {}", request.getSourceName(), request.getSourceUrl());

        AtomicInteger imported = new AtomicInteger(0);
        AtomicInteger duplicates = new AtomicInteger(0);
        AtomicInteger failed = new AtomicInteger(0);

        try {
            // Scrape apartments
            List<ScrapedApartmentDto> scrapedApartments = scraperClient.scrapeApartments(
                    request.getSourceUrl(),
                    request.getSourceName()
            );

            log.info("Scraped {} apartments from {}", scrapedApartments.size(), request.getSourceName());

            // Process each scraped apartment
            for (ScrapedApartmentDto dto : scrapedApartments) {
                try {
                    processScrapedApartment(dto, request.getSourceName(), adminUserId, 
                            imported, duplicates, failed);
                } catch (Exception e) {
                    log.error("Error processing scraped apartment: {}", dto.getExternalId(), e);
                    failed.incrementAndGet();
                }
            }

            return ScraperImportResponse.builder()
                    .totalScraped(scrapedApartments.size())
                    .imported(imported.get())
                    .duplicates(duplicates.get())
                    .failed(failed.get())
                    .build();

        } catch (Exception e) {
            log.error("Error during import from {}", request.getSourceName(), e);
            throw new RuntimeException("Import failed: " + e.getMessage(), e);
        }
    }

    private void processScrapedApartment(ScrapedApartmentDto dto, String sourceName, Long adminUserId,
                                        AtomicInteger imported, AtomicInteger duplicates, AtomicInteger failed) {
        try {
            String rawPayload = objectMapper.writeValueAsString(dto);

            // Check for duplicates
            if (deduplicationService.isDuplicate(dto, sourceName)) {
                ScrapedApartmentImport importRecord = ScrapedApartmentImport.builder()
                        .externalSource(sourceName)
                        .externalId(dto.getExternalId())
                        .rawPayload(rawPayload)
                        .importStatus(ScrapedApartmentImport.ImportStatus.DUPLICATE)
                        .build();
                importRepository.save(importRecord);
                duplicates.incrementAndGet();
                return;
            }

            // Create apartment
            Apartment apartment = Apartment.builder()
                    .ownerId(adminUserId)
                    .title(dto.getTitle())
                    .description(dto.getDescription())
                    .address(dto.getAddress())
                    .city(dto.getCity())
                    .state(dto.getState())
                    .zipCode(dto.getZipCode())
                    .country(dto.getCountry())
                    .pricePerMonth(dto.getPricePerMonth())
                    .bedrooms(dto.getBedrooms())
                    .bathrooms(dto.getBathrooms())
                    .squareFeet(dto.getSquareFeet())
                    .status(ApartmentStatus.AVAILABLE)
                    .sourceType(SourceType.SCRAPED)
                    .sourceUrl(dto.getSourceUrl())
                    .viewCount(0)
                    .build();

            apartment = apartmentRepository.save(apartment);

            // Save import record
            ScrapedApartmentImport importRecord = ScrapedApartmentImport.builder()
                    .externalSource(sourceName)
                    .externalId(dto.getExternalId())
                    .rawPayload(rawPayload)
                    .importStatus(ScrapedApartmentImport.ImportStatus.IMPORTED)
                    .importedApartmentId(apartment.getId())
                    .build();
            importRepository.save(importRecord);

            imported.incrementAndGet();
            log.info("Successfully imported apartment: {} as ID: {}", dto.getTitle(), apartment.getId());

        } catch (Exception e) {
            log.error("Error processing apartment: {}", dto.getExternalId(), e);

            try {
                String rawPayload = objectMapper.writeValueAsString(dto);
                ScrapedApartmentImport importRecord = ScrapedApartmentImport.builder()
                        .externalSource(sourceName)
                        .externalId(dto.getExternalId())
                        .rawPayload(rawPayload)
                        .importStatus(ScrapedApartmentImport.ImportStatus.FAILED)
                        .errorMessage(e.getMessage())
                        .build();
                importRepository.save(importRecord);
            } catch (Exception ex) {
                log.error("Error saving failed import record", ex);
            }

            failed.incrementAndGet();
        }
    }
}
