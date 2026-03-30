package com.example.concairge.scraper.service;

import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.scraper.dto.ScrapedApartmentDto;
import com.example.concairge.scraper.entity.ScrapedApartmentImport;
import com.example.concairge.scraper.repository.ScrapedApartmentImportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeduplicationService {

    private final ApartmentRepository apartmentRepository;
    private final ScrapedApartmentImportRepository importRepository;

    public boolean isDuplicate(ScrapedApartmentDto dto, String externalSource) {
        log.debug("Checking for duplicate: {}", dto.getExternalId());

        // Check if already imported from same source
        if (importRepository.existsByExternalSourceAndExternalId(externalSource, dto.getExternalId())) {
            log.info("Duplicate found by external ID: {}", dto.getExternalId());
            return true;
        }

        // Check by address similarity (basic check)
        if (dto.getAddress() != null && !dto.getAddress().isEmpty()) {
            String normalizedAddress = normalizeAddress(dto.getAddress());
            Optional<Apartment> existing = apartmentRepository.findAll().stream()
                    .filter(apt -> normalizeAddress(apt.getAddress()).equals(normalizedAddress)
                            && apt.getCity().equalsIgnoreCase(dto.getCity()))
                    .findFirst();

            if (existing.isPresent()) {
                log.info("Duplicate found by address: {}", dto.getAddress());
                return true;
            }
        }

        log.debug("No duplicate found for: {}", dto.getExternalId());
        return false;
    }

    private String normalizeAddress(String address) {
        if (address == null) {
            return "";
        }
        return address.toLowerCase()
                .replaceAll("[^a-z0-9]", "")
                .trim();
    }
}
