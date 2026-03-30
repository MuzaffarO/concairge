package com.example.concairge.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorListResponse {
    private List<ErrorEntry> errors;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorEntry {
        private LocalDateTime timestamp;
        private String errorType;
        private String message;
        private Long entityId;
    }
}
