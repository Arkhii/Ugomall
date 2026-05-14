package com.ugomall.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 网关鉴权白名单配置,通过 ugomall.gateway.auth.* 注入。
 * 白名单内的路径不做 JWT 校验直接放行,典型场景:登录、注册、商品浏览、健康检查。
 */
@Data
@ConfigurationProperties(prefix = "ugomall.gateway.auth")
public class AuthProperties {

    /** Ant 风格白名单路径,如 /auth/login、/product/** */
    private List<String> whitelist = new ArrayList<>();
}
