package com.example.concairge.ai.cache;

import com.example.concairge.ai.entity.AiRequestCache;
import com.example.concairge.ai.repository.AiRequestCacheRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiCacheService {

    private final AiRequestCacheRepository cacheRepository;
    private final ObjectMapper objectMapper;

    @Value("${app.ai.cache-ttl-hours:6}")
    private int cacheTtlHours;

    public <T> Optional<T> getCachedResponse(String cacheKey, Class<T> responseType) {
        try {
            log.debug("Looking for cached response with key: {}", cacheKey);

            Optional<AiRequestCache> cached = cacheRepository
                    .findByCacheKeyAndExpiresAtAfter(cacheKey, LocalDateTime.now());

            if (cached.isPresent()) {
                log.info("Cache hit for key: {}", cacheKey);
                T response = objectMapper.readValue(cached.get().getResponsePayload(), responseType);
                return Optional.of(response);
            }

            log.debug("Cache miss for key: {}", cacheKey);
            return Optional.empty();

        } catch (Exception e) {
            log.error("Error retrieving cached response", e);
            return Optional.empty();
        }
    }

    @Transactional
    public void cacheResponse(String cacheKey, String requestType, Object requestPayload, Object response) {
        try {
            log.debug("Caching response with key: {}", cacheKey);

            String requestPayloadHash = generateHash(objectMapper.writeValueAsString(requestPayload));
            String responsePayload = objectMapper.writeValueAsString(response);

            AiRequestCache cache = AiRequestCache.builder()
                    .cacheKey(cacheKey)
                    .requestType(requestType)
                    .requestPayloadHash(requestPayloadHash)
                    .responsePayload(responsePayload)
                    .expiresAt(LocalDateTime.now().plusHours(cacheTtlHours))
                    .build();

            cacheRepository.save(cache);
            log.info("Cached response for key: {}", cacheKey);

        } catch (Exception e) {
            log.error("Error caching response", e);
        }
    }

    @Scheduled(cron = "0 0 * * * *") // Run every hour
    @Transactional
    public void cleanupExpiredCache() {
        try {
            log.debug("Starting cache cleanup");
            int deleted = cacheRepository.deleteByExpiresAtBefore(LocalDateTime.now());
            if (deleted > 0) {
                log.info("Cleaned up {} expired cache entries", deleted);
            }
        } catch (Exception e) {
            log.error("Error during cache cleanup", e);
        }
    }

    private String generateHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("Error generating hash", e);
            return String.valueOf(input.hashCode());
        }
    }
}
