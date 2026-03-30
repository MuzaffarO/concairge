package com.example.concairge.ai.repository;

import com.example.concairge.ai.entity.AiRequestCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface AiRequestCacheRepository extends JpaRepository<AiRequestCache, Long> {

    @Query("SELECT a FROM AiRequestCache a WHERE a.cacheKey = :cacheKey AND a.expiresAt > :now")
    Optional<AiRequestCache> findByCacheKeyAndExpiresAtAfter(
            @Param("cacheKey") String cacheKey,
            @Param("now") LocalDateTime now
    );

    @Modifying
    @Query("DELETE FROM AiRequestCache a WHERE a.expiresAt < :now")
    int deleteByExpiresAtBefore(@Param("now") LocalDateTime now);
}
