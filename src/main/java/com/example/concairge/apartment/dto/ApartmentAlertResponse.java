package com.example.concairge.apartment.dto;

import com.example.concairge.common.constants.AlertSeverity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApartmentAlertResponse {

    private Long id;
    private Long apartmentId;
    private String title;
    private String description;
    private AlertSeverity severity;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
}
