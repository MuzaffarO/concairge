package com.example.concairge.scraper.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScraperImportRequest {
    @NotBlank(message = "Source URL is required")
    private String sourceUrl;

    @NotBlank(message = "Source name is required")
    private String sourceName;
}
