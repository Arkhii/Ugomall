package com.ugomall.auth.service;

import com.ugomall.auth.client.UserClient;
import com.ugomall.auth.dto.LoginRequest;
import com.ugomall.auth.dto.RefreshTokenRequest;
import com.ugomall.auth.dto.RegisterRequest;
import com.ugomall.auth.dto.RegisterResponse;
import com.ugomall.auth.dto.TokenResponse;
import com.ugomall.auth.dto.UserAuthInfoDTO;
import com.ugomall.auth.dto.UserRegisterRequestDTO;
import com.ugomall.auth.dto.UserRegisterResponseDTO;
import com.ugomall.common.constant.CommonConstants;
import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.jwt.JwtProperties;
import com.ugomall.common.jwt.JwtUtils;
import com.ugomall.common.result.Result;
import com.ugomall.common.result.ResultCode;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserClient userClient;
    private final JwtUtils jwtUtils;
    private final JwtProperties jwtProperties;
    private final StringRedisTemplate stringRedisTemplate;

    public TokenResponse login(LoginRequest request) {
        Result<UserAuthInfoDTO> result = userClient.getByUsername(request.getUsername());
        if (result == null || !result.isSuccess() || result.getData() == null) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        UserAuthInfoDTO user = result.getData();
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "user is disabled");
        }

        if (!BCrypt.checkpw(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        return issueTokenPair(user.getId(), user.getUsername());
    }

    public RegisterResponse register(RegisterRequest request) {
        UserRegisterRequestDTO payload = new UserRegisterRequestDTO();
        payload.setUsername(request.getUsername());
        payload.setPassword(request.getPassword());
        payload.setNickname(request.getNickname());

        Result<UserRegisterResponseDTO> result = userClient.register(payload);
        if (result == null || !result.isSuccess() || result.getData() == null || result.getData().getUserId() == null) {
            throw new BusinessException(ResultCode.FAIL, "register failed");
        }

        return new RegisterResponse(result.getData().getUserId());
    }

    public TokenResponse refresh(RefreshTokenRequest request) {
        String refreshToken = normalizeToken(request.getRefreshToken());
        Claims claims = jwtUtils.parseQuietly(refreshToken);
        if (claims == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "invalid refresh token");
        }

        Long userId = jwtUtils.getUserId(claims);
        String username = jwtUtils.getUsername(claims);
        if (username == null || username.isBlank()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "invalid refresh token");
        }

        String refreshKey = refreshKey(userId);
        String savedToken = stringRedisTemplate.opsForValue().get(refreshKey);
        if (savedToken == null || !savedToken.equals(refreshToken)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "refresh token expired");
        }

        Result<UserAuthInfoDTO> result = userClient.getByUsername(username);
        if (result == null || !result.isSuccess() || result.getData() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "user not found");
        }

        UserAuthInfoDTO user = result.getData();
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "user is disabled");
        }

        return issueTokenPair(user.getId(), user.getUsername());
    }

    public void logout(String authHeader) {
        if (authHeader == null || !authHeader.startsWith(CommonConstants.TOKEN_PREFIX)) {
            return;
        }

        String accessToken = authHeader.substring(CommonConstants.TOKEN_PREFIX.length());
        Claims claims = jwtUtils.parseQuietly(accessToken);
        if (claims == null) {
            return;
        }

        Long userId = jwtUtils.getUserId(claims);
        long ttlMillis = claims.getExpiration().getTime() - System.currentTimeMillis();
        if (ttlMillis > 0) {
            stringRedisTemplate.opsForValue().set(accessBlacklistKey(accessToken), "1", Duration.ofMillis(ttlMillis));
        }

        stringRedisTemplate.delete(refreshKey(userId));
    }

    public boolean isAccessTokenBlacklisted(String accessToken) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(accessBlacklistKey(accessToken)));
    }

    private TokenResponse issueTokenPair(Long userId, String username) {
        Map<String, Object> extras = new HashMap<>();
        String access = jwtUtils.createAccessToken(userId, username, extras);
        String refresh = jwtUtils.createRefreshToken(userId, username);

        stringRedisTemplate.opsForValue().set(
                refreshKey(userId),
                refresh,
                jwtProperties.getRefreshTokenExpire(),
                TimeUnit.MILLISECONDS
        );

        return new TokenResponse(access, refresh, jwtProperties.getAccessTokenExpire() / 1000);
    }

    private String refreshKey(Long userId) {
        return CommonConstants.AUTH_REFRESH_KEY_PREFIX + userId;
    }

    private String accessBlacklistKey(String accessToken) {
        String fingerprint = DigestUtils.md5DigestAsHex(accessToken.getBytes(StandardCharsets.UTF_8));
        return CommonConstants.AUTH_ACCESS_BLACKLIST_KEY_PREFIX + fingerprint;
    }

    private String normalizeToken(String token) {
        if (token == null) {
            return null;
        }
        String normalized = token.trim();
        if (normalized.regionMatches(true, 0, CommonConstants.TOKEN_PREFIX, 0, CommonConstants.TOKEN_PREFIX.length())) {
            normalized = normalized.substring(CommonConstants.TOKEN_PREFIX.length()).trim();
        }
        return normalized;
    }
}
