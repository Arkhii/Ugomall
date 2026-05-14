package com.ugomall.gateway.filter;

import com.alibaba.fastjson2.JSON;
import com.ugomall.common.constant.CommonConstants;
import com.ugomall.common.jwt.JwtUtils;
import com.ugomall.common.result.Result;
import com.ugomall.common.result.ResultCode;
import com.ugomall.gateway.config.AuthProperties;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.DigestUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtUtils jwtUtils;
    private final AuthProperties authProperties;
    private final ReactiveStringRedisTemplate reactiveStringRedisTemplate;

    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (isWhitelist(path)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(CommonConstants.HEADER_AUTH);
        if (authHeader == null || !authHeader.startsWith(CommonConstants.TOKEN_PREFIX)) {
            return unauthorized(exchange, "missing access token");
        }
        String token = authHeader.substring(CommonConstants.TOKEN_PREFIX.length());

        Claims claims = jwtUtils.parseQuietly(token);
        if (claims == null) {
            return unauthorized(exchange, "token invalid or expired");
        }

        return reactiveStringRedisTemplate.hasKey(accessBlacklistKey(token))
                .flatMap(blacklisted -> {
                    if (Boolean.TRUE.equals(blacklisted)) {
                        return unauthorized(exchange, "token has been logged out");
                    }

                    Long userId = jwtUtils.getUserId(claims);
                    String username = jwtUtils.getUsername(claims);
                    ServerHttpRequest mutated = request.mutate()
                            .header(CommonConstants.HEADER_USER_ID, String.valueOf(userId))
                            .header(CommonConstants.HEADER_USERNAME, username == null ? "" : username)
                            .build();
                    return chain.filter(exchange.mutate().request(mutated).build());
                });
    }

    private boolean isWhitelist(String path) {
        for (String pattern : authProperties.getWhitelist()) {
            if (MATCHER.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        Result<Void> body = Result.fail(ResultCode.UNAUTHORIZED, message);
        byte[] bytes = JSON.toJSONString(body).getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    private String accessBlacklistKey(String accessToken) {
        String fingerprint = DigestUtils.md5DigestAsHex(accessToken.getBytes(StandardCharsets.UTF_8));
        return CommonConstants.AUTH_ACCESS_BLACKLIST_KEY_PREFIX + fingerprint;
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
