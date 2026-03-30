package com.example.concairge.apartment.dto;

import com.example.concairge.common.constants.ApartmentStatus;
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
public class ApartmentListItemResponse {

    private Long id;
    private String title;
    private String address;
    private String city;
    private String state;
    private BigDecimal pricePerMonth;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer squareFeet;
    private Boolean furnished;
    private LocalDate availableFrom;
    private ApartmentStatus status;
    private String primaryImageUrl;
    private Integer viewCount;
}
