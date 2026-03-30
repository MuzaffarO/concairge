package com.example.concairge.scraper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScrapedApartmentDto {
    private String externalId;
    private String title;
    private String description;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private BigDecimal pricePerMonth;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer squareFeet;
    private List<String> imageUrls;
    private String sourceUrl;
}
