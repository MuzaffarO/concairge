package com.example.concairge.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingApprovalRequest {
    // Empty DTO - approval doesn't require additional data
    // Can add optional message in the future if needed
    private String message;
}
