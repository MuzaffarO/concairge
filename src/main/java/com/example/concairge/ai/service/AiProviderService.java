package com.example.concairge.ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiProviderService {

    // TODO: Integrate Spring AI OpenAI when API key is configured
    // For now, using mock implementation for compilation

    @Value("${app.ai.timeout-seconds:30}")
    private int timeoutSeconds;

    @Value("${app.ai.max-prompt-length:2000}")
    private int maxPromptLength;

    public String generateResponse(String prompt) {
        log.warn("Using mock AI service - configure Spring AI with OpenAI API key for real implementation");

        if (prompt.length() > maxPromptLength) {
            log.warn("Prompt exceeds max length, truncating from {} to {}", prompt.length(), maxPromptLength);
            prompt = prompt.substring(0, maxPromptLength);
        }

        // Mock response for now
        return "This is a mock AI response. Please configure OpenAI API key to get real AI responses. Prompt received: " +
               prompt.substring(0, Math.min(100, prompt.length())) + "...";
    }

    public String generateResponseWithSystemMessage(String systemMessage, String userPrompt) {
        log.warn("Using mock AI service - configure Spring AI with OpenAI API key for real implementation");

        if (userPrompt.length() > maxPromptLength) {
            userPrompt = userPrompt.substring(0, maxPromptLength);
        }

        // Mock response for now
        return "This is a mock AI response with system context. System: " + systemMessage +
               ". User prompt: " + userPrompt.substring(0, Math.min(100, userPrompt.length())) + "...";
    }
}
