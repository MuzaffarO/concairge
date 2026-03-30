package com.example.concairge.scraper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScraperImportResponse {
    private Long importId;
    private Integer totalScraped;
    private Integer imported;
    private Integer duplicates;
    private Integer failed;
}
