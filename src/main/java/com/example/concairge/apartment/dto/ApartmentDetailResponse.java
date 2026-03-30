package com.example.concairge.apartment.dto;

import com.example.concairge.common.constants.ApartmentStatus;
import com.example.concairge.common.constants.SourceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApartmentDetailResponse {

    private Long id;
    private Long ownerId;
    private String title;
    private String description;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private BigDecimal pricePerMonth;
    private BigDecimal securityDeposit;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer squareFeet;
    private Integer floorNumber;
    private Integer totalFloors;
    private Boolean furnished;
    private Boolean petsAllowed;
    private Boolean parkingAvailable;
    private Boolean gymAvailable;
    private Boolean poolAvailable;
    private Boolean laundryAvailable;
    private LocalDate availableFrom;
    private Integer minimumLeaseMonths;
    private ApartmentStatus status;
    private SourceType sourceType;
    private String sourceUrl;
    private Integer viewCount;
    private List<String> imageUrls;
    private List<ApartmentAlertResponse> alerts;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
