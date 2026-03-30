package com.example.concairge.apartment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApartmentSearchRequest {

    private String city;
    private String state;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minBedrooms;
    private Integer maxBedrooms;
    private Integer minBathrooms;
    private Integer minSquareFeet;
    private Boolean furnished;
    private Boolean petsAllowed;
    private Boolean parkingAvailable;
    private Boolean gymAvailable;
    private Boolean poolAvailable;
    private Boolean laundryAvailable;
    private LocalDate availableFrom;
    private Integer page = 0;
    private Integer size = 20;
    private String sortBy = "createdAt";
    private String sortDirection = "DESC";
}
