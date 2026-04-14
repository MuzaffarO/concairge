package com.example.concairge.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Slf4j
@Service
public class JwtService {

    private static final int MIN_HS256_KEY_BYTES = 32;

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private Long jwtExpiration;

    @Value("${app.jwt.refresh-expiration}")
    private Long refreshExpiration;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, refreshExpiration);
    }

    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(resolveSecretBytes());
    }

    private byte[] resolveSecretBytes() {
        String configuredSecret = secret == null ? "" : secret.trim();
        if (configuredSecret.isEmpty()) {
            throw new IllegalStateException("JWT secret is empty. Configure app.jwt.secret with a non-empty value.");
        }

        byte[] base64Bytes = tryDecodeBase64(configuredSecret);
        if (base64Bytes != null && base64Bytes.length >= MIN_HS256_KEY_BYTES) {
            return base64Bytes;
        }

        byte[] base64UrlBytes = tryDecodeBase64Url(configuredSecret);
        if (base64UrlBytes != null && base64UrlBytes.length >= MIN_HS256_KEY_BYTES) {
            return base64UrlBytes;
        }

        byte[] rawBytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
        if (rawBytes.length >= MIN_HS256_KEY_BYTES) {
            log.warn("JWT secret is treated as plain text. Prefer a Base64-encoded secret for production deployments.");
            return rawBytes;
        }

        throw new IllegalStateException("JWT secret must be at least 32 bytes for HS256. Provide a longer plain text value or a valid Base64/Base64URL encoded key.");
    }

    private byte[] tryDecodeBase64(String configuredSecret) {
        try {
            return Decoders.BASE64.decode(configuredSecret);
        } catch (DecodingException ex) {
            return null;
        }
    }

    private byte[] tryDecodeBase64Url(String configuredSecret) {
        try {
            return Decoders.BASE64URL.decode(configuredSecret);
        } catch (DecodingException ex) {
            return null;
        }
    }

    public Long getJwtExpiration() {
        return jwtExpiration;
    }
}
