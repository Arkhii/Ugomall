# Ugomall 优购商城

基于 Spring Cloud 微服务架构的电商平台，从零开始逐步构建。

## 技术栈

| 层级 | 选型 |
| --- | --- |
| JDK | 17 |
| 构建工具 | Maven(多模块) |
| 微服务框架 | Spring Boot 3.2 + Spring Cloud 2023 + Spring Cloud Alibaba 2023 |
| 服务治理 | Nacos(注册 + 配置)、Spring Cloud Gateway、Sentinel |
| 安全认证 | Spring Security + JWT |
| 持久层 | MySQL 8 + MyBatis-Plus + Druid |
| 缓存 | Redis 7 |
| 搜索 | Elasticsearch 8 |
| 消息队列 | RabbitMQ |
| 文档 | Knife4j (OpenAPI 3) |
| 工具 | Hutool、Fastjson2、Lombok |
| 前端 | Vue 3 + Vite + Element Plus(独立工程，后续添加) |

## 当前进度

更新时间：2026-05-07

- [x] 父 POM(`pom.xml`)统一依赖与版本
- [x] 公共模块 `ugomall-common`(统一响应、错误码、业务异常、全局异常处理、分页、常量、JWT 工具)
- [x] 本地中间件 `docker/docker-compose.yml`(MySQL / Redis / Nacos / RabbitMQ / ES / Kibana)
- [x] 网关 `ugomall-gateway` 基础能力(静态路由、JWT 全局过滤、白名单配置)
- [x] 认证 `ugomall-auth` 基础能力(登录接口、JWT 签发、内存用户 mock)
- [x] `.gitignore`
- [ ] 用户 `ugomall-user`
- [ ] 商品 `ugomall-product`
- [ ] 购物车 `ugomall-cart`
- [ ] 订单 `ugomall-order`
- [ ] 支付 `ugomall-payment`
- [ ] 库存 `ugomall-stock`
- [ ] 营销 `ugomall-coupon`
- [ ] 搜索 `ugomall-search`
- [ ] 前端工程

## 快速开始

```bash
# 1. 启动本地中间件(需要 Docker)
docker compose -f docker/docker-compose.yml up -d

# 2. 全量构建
mvn clean install
```

更多说明见：
- [`CLAUDE.md`](./CLAUDE.md) — 架构总览与开发约定
- [`docker/README.md`](./docker/README.md) — 中间件账号、端口、数据卷
- [`AGENTS.md`](./AGENTS.md) — 仓库协作与贡献指南
