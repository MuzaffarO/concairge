package com.example.concairge.ai.service;

import com.example.concairge.ai.cache.AiCacheService;
import com.example.concairge.ai.dto.ChatMessageResponse;
import com.example.concairge.ai.dto.ChatRequest;
import com.example.concairge.ai.dto.ChatResponse;
import com.example.concairge.ai.dto.ChatSessionResponse;
import com.example.concairge.ai.entity.ChatMessage;
import com.example.concairge.ai.entity.ChatSession;
import com.example.concairge.ai.repository.ChatMessageRepository;
import com.example.concairge.ai.repository.ChatSessionRepository;
import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.common.constants.SenderType;
import com.example.concairge.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ApartmentRepository apartmentRepository;
    private final AiProviderService aiProviderService;
    private final PromptTemplateFactory promptTemplateFactory;
    private final AiCacheService aiCacheService;

    @Transactional
    public ChatResponse processChat(Long userId, ChatRequest request) {
        log.info("Processing chat for user: {}, sessionId: {}", userId, request.getSessionId());

        // Get or create session
        ChatSession session;
        if (request.getSessionId() != null) {
            session = chatSessionRepository.findByIdAndUserId(request.getSessionId(), userId)
                    .orElseThrow(() -> new NotFoundException("Chat session not found: " + request.getSessionId()));
        } else {
            session = createNewSession(userId, request.getApartmentId(), request.getQuestion());
        }

        // Check cache
        String cacheKey = generateCacheKey(session.getId(), request.getQuestion());
        Optional<ChatResponse> cached = aiCacheService.getCachedResponse(cacheKey, ChatResponse.class);
        if (cached.isPresent()) {
            ChatResponse response = cached.get();
            response.setCached(true);
            response.setSessionId(session.getId());
            return response;
        }

        // Get apartment context if available
        Apartment apartment = null;
        if (session.getApartmentId() != null) {
            apartment = apartmentRepository.findById(session.getApartmentId()).orElse(null);
        }

        // Get conversation history
        String conversationHistory = buildConversationHistory(session.getId());

        // Generate AI response
        String systemMessage = promptTemplateFactory.generateChatSystemMessage();
        String userPrompt = promptTemplateFactory.generateChatPrompt(
                request.getQuestion(), apartment, conversationHistory
        );
        String aiAnswer = aiProviderService.generateResponseWithSystemMessage(systemMessage, userPrompt);

        // Save user message
        ChatMessage userMessage = ChatMessage.builder()
                .session(session)
                .senderType(SenderType.USER)
                .content(request.getQuestion())
                .build();
        chatMessageRepository.save(userMessage);

        // Save AI message
        ChatMessage aiMessage = ChatMessage.builder()
                .session(session)
                .senderType(SenderType.AI)
                .content(aiAnswer)
                .build();
        chatMessageRepository.save(aiMessage);

        // Build response
        List<String> sources = new ArrayList<>();
        if (apartment != null) {
            sources.add("Apartment: " + apartment.getTitle());
        }
        sources.add("ConciAIrge Knowledge Base");

        ChatResponse response = ChatResponse.builder()
                .answer(aiAnswer)
                .sources(sources)
                .cached(false)
                .sessionId(session.getId())
                .build();

        // Cache the response
        aiCacheService.cacheResponse(cacheKey, "CHAT", request, response);

        log.info("Successfully processed chat for session: {}", session.getId());
        return response;
    }

    @Transactional(readOnly = true)
    public Page<ChatSessionResponse> getUserSessions(Long userId, Pageable pageable) {
        log.debug("Fetching chat sessions for user: {}", userId);

        Page<ChatSession> sessions = chatSessionRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

        return sessions.map(session -> {
            long messageCount = chatMessageRepository.countBySessionId(session.getId());
            return ChatSessionResponse.builder()
                    .id(session.getId())
                    .title(session.getTitle())
                    .apartmentId(session.getApartmentId())
                    .createdAt(session.getCreatedAt())
                    .messageCount(messageCount)
                    .build();
        });
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getSessionMessages(Long userId, Long sessionId) {
        log.debug("Fetching messages for session: {}", sessionId);

        ChatSession session = chatSessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new NotFoundException("Chat session not found: " + sessionId));

        List<ChatMessage> messages = chatMessageRepository.findBySessionIdOrderByCreatedAt(sessionId);

        return messages.stream()
                .map(message -> ChatMessageResponse.builder()
                        .id(message.getId())
                        .senderType(message.getSenderType())
                        .content(message.getContent())
                        .createdAt(message.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    private ChatSession createNewSession(Long userId, Long apartmentId, String firstQuestion) {
        log.info("Creating new chat session for user: {}", userId);

        String title = generateSessionTitle(firstQuestion);

        ChatSession session = ChatSession.builder()
                .userId(userId)
                .apartmentId(apartmentId)
                .title(title)
                .messages(new ArrayList<>())
                .build();

        return chatSessionRepository.save(session);
    }

    private String buildConversationHistory(Long sessionId) {
        List<ChatMessage> messages = chatMessageRepository.findBySessionIdOrderByCreatedAt(sessionId);

        if (messages.isEmpty()) {
            return "";
        }

        // Get last 10 messages for context
        return messages.stream()
                .skip(Math.max(0, messages.size() - 10))
                .map(msg -> msg.getSenderType() + ": " + msg.getContent())
                .collect(Collectors.joining("\n"));
    }

    private String generateSessionTitle(String firstQuestion) {
        if (firstQuestion.length() > 50) {
            return firstQuestion.substring(0, 47) + "...";
        }
        return firstQuestion;
    }

    private String generateCacheKey(Long sessionId, String question) {
        return String.format("chat_%d_%d", sessionId, question.hashCode());
    }
}
