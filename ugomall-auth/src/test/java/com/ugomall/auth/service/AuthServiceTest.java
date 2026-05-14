package com.ugomall.auth.service;

import com.ugomall.auth.client.UserClient;
import com.ugomall.auth.dto.LoginRequest;
import com.ugomall.auth.dto.RefreshTokenRequest;
import com.ugomall.auth.dto.TokenResponse;
import com.ugomall.auth.dto.UserAuthInfoDTO;
import com.ugomall.common.constant.CommonConstants;
import com.ugomall.common.jwt.JwtProperties;
import com.ugomall.common.jwt.JwtUtils;
import com.ugomall.common.result.Result;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserClient userClient;
    @Mock
    private JwtUtils jwtUtils;
    @Mock
    private JwtProperties jwtProperties;
    @Mock
    private StringRedisTemplate stringRedisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userClient, jwtUtils, jwtProperties, stringRedisTemplate);
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void loginShouldIssueAndPersistTokenPair() {
        String rawPassword = "123456";
        UserAuthInfoDTO user = new UserAuthInfoDTO();
        user.setId(1001L);
        user.setUsername("alice");
        user.setStatus(1);
        user.setPasswordHash(BCrypt.hashpw(rawPassword, BCrypt.gensalt()));
        when(userClient.getByUsername("alice")).thenReturn(Result.success(user));
        when(jwtUtils.createAccessToken(eq(1001L), eq("alice"), any())).thenReturn("access-token");
        when(jwtUtils.createRefreshToken(1001L, "alice")).thenReturn("refresh-token");
        when(jwtProperties.getAccessTokenExpire()).thenReturn(7200000L);
        when(jwtProperties.getRefreshTokenExpire()).thenReturn(604800000L);

        LoginRequest request = new LoginRequest();
        request.setUsername("alice");
        request.setPassword(rawPassword);

        TokenResponse response = authService.login(request);

        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals(7200L, response.getExpiresIn());
        verify(valueOperations).set(
                CommonConstants.AUTH_REFRESH_KEY_PREFIX + "1001",
                "refresh-token",
                604800000L,
                java.util.concurrent.TimeUnit.MILLISECONDS
        );
    }

    @Test
    void refreshShouldAcceptBearerPrefixAndWhitespace() {
        Claims claims = org.mockito.Mockito.mock(Claims.class);
        when(jwtUtils.parseQuietly("refresh-token")).thenReturn(claims);
        when(jwtUtils.getUserId(claims)).thenReturn(1001L);
        when(jwtUtils.getUsername(claims)).thenReturn("alice");
        when(valueOperations.get(CommonConstants.AUTH_REFRESH_KEY_PREFIX + "1001")).thenReturn("refresh-token");

        UserAuthInfoDTO user = new UserAuthInfoDTO();
        user.setId(1001L);
        user.setUsername("alice");
        user.setStatus(1);
        user.setPasswordHash("ignored");
        when(userClient.getByUsername("alice")).thenReturn(Result.success(user));

        when(jwtUtils.createAccessToken(eq(1001L), eq("alice"), any())).thenReturn("new-access");
        when(jwtUtils.createRefreshToken(1001L, "alice")).thenReturn("new-refresh");
        when(jwtProperties.getAccessTokenExpire()).thenReturn(7200000L);
        when(jwtProperties.getRefreshTokenExpire()).thenReturn(604800000L);

        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("  Bearer refresh-token  ");

        TokenResponse response = authService.refresh(request);

        assertEquals("new-access", response.getAccessToken());
        assertEquals("new-refresh", response.getRefreshToken());
        verify(jwtUtils).parseQuietly("refresh-token");
    }

    @Test
    void logoutShouldBlacklistAccessTokenAndDeleteRefreshSession() {
        String accessToken = "access-token";
        String blacklistKey = CommonConstants.AUTH_ACCESS_BLACKLIST_KEY_PREFIX
                + DigestUtils.md5DigestAsHex(accessToken.getBytes(StandardCharsets.UTF_8));
        Claims claims = org.mockito.Mockito.mock(Claims.class);
        when(jwtUtils.parseQuietly(accessToken)).thenReturn(claims);
        when(jwtUtils.getUserId(claims)).thenReturn(1001L);
        when(claims.getExpiration()).thenReturn(new Date(System.currentTimeMillis() + 60000));

        authService.logout(CommonConstants.TOKEN_PREFIX + accessToken);

        ArgumentCaptor<Duration> durationCaptor = ArgumentCaptor.forClass(Duration.class);
        verify(valueOperations).set(
                eq(blacklistKey),
                eq("1"),
                durationCaptor.capture()
        );
        assertTrue(durationCaptor.getValue().toMillis() > 0);
        verify(stringRedisTemplate).delete(CommonConstants.AUTH_REFRESH_KEY_PREFIX + "1001");
    }
}
