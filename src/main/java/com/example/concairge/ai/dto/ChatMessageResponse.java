package com.example.concairge.ai.dto;

import com.example.concairge.common.constants.SenderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageResponse {
    private Long id;
    private SenderType senderType;
    private String content;
    private LocalDateTime createdAt;
}
