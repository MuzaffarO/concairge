package com.example.concairge.scraper.repository;

import com.example.concairge.scraper.entity.ScrapedApartmentImport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScrapedApartmentImportRepository extends JpaRepository<ScrapedApartmentImport, Long> {

    Optional<ScrapedApartmentImport> findByExternalSourceAndExternalId(String externalSource, String externalId);

    boolean existsByExternalSourceAndExternalId(String externalSource, String externalId);

    Page<ScrapedApartmentImport> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
