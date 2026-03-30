package com.example.concairge.booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProlongBookingRequest {

    @NotNull(message = "New end date is required")
    @Future(message = "New end date must be in the future")
    private LocalDate newEndDate;
}
