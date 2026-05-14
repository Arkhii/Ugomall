package com.ugomall.common.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ugomall.jwt")
public class JwtProperties {

    /** Required via env var or Nacos config */
    private String secret;

    private long accessTokenExpire = 2 * 60 * 60 * 1000L;

    private long refreshTokenExpire = 7 * 24 * 60 * 60 * 1000L;

    private String issuer = "ugomall";
}
