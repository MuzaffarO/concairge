package com.example.concairge.scraper.controller;

import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.common.api.ApiResponse;
import com.example.concairge.common.constants.Constants;
import com.example.concairge.scraper.dto.ScraperImportRequest;
import com.example.concairge.scraper.dto.ScraperImportResponse;
import com.example.concairge.scraper.entity.ScrapedApartmentImport;
import com.example.concairge.scraper.repository.ScrapedApartmentImportRepository;
import com.example.concairge.scraper.service.ScraperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(Constants.API_V1 + "/admin/scraper")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Scraper", description = "Web scraping and apartment import APIs")
public class ScraperController {

    private final ScraperService scraperService;
    private final ScrapedApartmentImportRepository importRepository;

    @PostMapping("/import")
    @Operation(summary = "Import apartments from external source")
    public ApiResponse<ScraperImportResponse> importApartments(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody ScraperImportRequest request) {

        ScraperImportResponse response = scraperService.triggerImport(request, currentUser.getId());
        return ApiResponse.success(response);
    }

    @GetMapping("/imports")
    @Operation(summary = "Get all import records")
    public ApiResponse<Page<ScrapedApartmentImport>> getImports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, Constants.MAX_PAGE_SIZE));
        Page<ScrapedApartmentImport> imports = importRepository.findAllByOrderByCreatedAtDesc(pageable);
        return ApiResponse.success(imports);
    }
}
