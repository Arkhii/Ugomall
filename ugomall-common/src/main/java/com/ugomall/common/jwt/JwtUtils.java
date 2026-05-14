package com.ugomall.common.jwt;

import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class JwtUtils {

    private final JwtProperties properties;

    private SecretKey signKey() {
        if (properties.getSecret() == null || properties.getSecret().isBlank()) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "JWT secret is not configured");
        }
        if (properties.getSecret().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "JWT secret length must be at least 32 bytes");
        }
        return Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(Long userId, String username, Map<String, Object> extras) {
        return buildToken(userId, username, extras, properties.getAccessTokenExpire());
    }

    public String createRefreshToken(Long userId, String username) {
        return buildToken(userId, username, null, properties.getRefreshTokenExpire());
    }

    public String createRefreshToken(Long userId) {
        return createRefreshToken(userId, null);
    }

    private String buildToken(Long userId, String username, Map<String, Object> extras, long ttl) {
        Date now = new Date();
        Map<String, Object> claims = new HashMap<>();
        if (username != null) {
            claims.put("username", username);
        }
        if (extras != null && !extras.isEmpty()) {
            claims.putAll(extras);
        }
        return Jwts.builder()
                .issuer(properties.getIssuer())
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttl))
                .claims(claims)
                .signWith(signKey())
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(signKey())
                .requireIssuer(properties.getIssuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Claims parseQuietly(String token) {
        try {
            return parse(token);
        } catch (Exception e) {
            log.debug("JWT parse failed: {}", e.getMessage());
            return null;
        }
    }

    public Long getUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }

    public String getUsername(Claims claims) {
        Object username = claims.get("username");
        return username == null ? null : username.toString();
    }
}
