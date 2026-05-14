package com.ugomall.common.jwt;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 自动装配:被依赖方只要 import 本包(或开启自动装配)即可拿到 JwtUtils Bean。
 * 通过 META-INF/spring/...AutoConfiguration.imports 注册到 Spring Boot 3。
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtProperties.class)
public class JwtAutoConfiguration {

    @Bean
    public JwtUtils jwtUtils(JwtProperties properties) {
        return new JwtUtils(properties);
    }
}
