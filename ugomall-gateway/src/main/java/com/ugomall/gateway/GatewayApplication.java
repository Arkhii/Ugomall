package com.ugomall.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API 网关启动类。
 * 职责:
 *  - 路由分发到下游微服务(配置在 application.yml 或 Nacos)
 *  - JWT 解析,把用户身份转成 X-User-Id / X-Username 请求头给下游
 *  - 限流(Sentinel)
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
