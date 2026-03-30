package com.example.concairge.ai.controller;

import com.example.concairge.ai.dto.*;
import com.example.concairge.ai.service.ChatService;
import com.example.concairge.ai.service.ObserverService;
import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.common.api.ApiResponse;
import com.example.concairge.common.constants.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(Constants.API_V1 + "/ai")
@RequiredArgsConstructor
@Tag(name = "AI", description = "AI-powered features APIs")
public class AiController {

    private final ObserverService observerService;
    private final ChatService chatService;

    @GetMapping("/observer/apartments/{apartmentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get AI-powered area observation for an apartment")
    public ApiResponse<ObserverResponse> getApartmentObservation(
            @PathVariable Long apartmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        if (startDate == null) {
            startDate = LocalDate.now();
        }
        if (endDate == null) {
            endDate = startDate.plusDays(7);
        }

        ObserverResponse response = observerService.buildObserverResponse(apartmentId, startDate, endDate);
        return ApiResponse.success(response);
    }

    @PostMapping("/chat")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Chat with AI assistant about apartments")
    public ApiResponse<ChatResponse> chat(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody ChatRequest request) {

        ChatResponse response = chatService.processChat(currentUser.getId(), request);
        return ApiResponse.success(response);
    }

    @GetMapping("/chat/sessions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user's chat sessions")
    public ApiResponse<Page<ChatSessionResponse>> getChatSessions(
            @AuthenticationPrincipal SecurityUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, Constants.MAX_PAGE_SIZE));
        Page<ChatSessionResponse> sessions = chatService.getUserSessions(currentUser.getId(), pageable);
        return ApiResponse.success(sessions);
    }

    @GetMapping("/chat/sessions/{sessionId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get messages from a chat session")
    public ApiResponse<List<ChatMessageResponse>> getSessionMessages(
            @AuthenticationPrincipal SecurityUser currentUser,
            @PathVariable Long sessionId) {

        List<ChatMessageResponse> messages = chatService.getSessionMessages(currentUser.getId(), sessionId);
        return ApiResponse.success(messages);
    }
}
