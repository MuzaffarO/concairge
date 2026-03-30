package com.example.concairge.apartment.dto;

import jakarta.validation.constraints.*;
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
public class UpdateApartmentRequest {

    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal pricePerMonth;

    @DecimalMin(value = "0.00", message = "Security deposit cannot be negative")
    private BigDecimal securityDeposit;

    private Boolean furnished;

    private Boolean petsAllowed;

    private Boolean parkingAvailable;

    private Boolean gymAvailable;

    private Boolean poolAvailable;

    private Boolean laundryAvailable;

    private LocalDate availableFrom;

    @Min(value = 1, message = "Minimum lease months must be at least 1")
    private Integer minimumLeaseMonths;
}
