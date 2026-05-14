# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

**Ugomall(优购商城)** 是一个从零开始开发的 Java 电商平台,定位类似淘宝/京东/拼多多。项目采用微服务架构,按业务域拆分为独立模块。

## 技术栈

### 后端
- **框架**:Spring Cloud 微服务
- **JDK**:17(LTS)
- **构建工具**:Maven(多模块聚合)
- **服务治理**:Nacos(注册中心+配置中心)、Spring Cloud Gateway(网关)、Sentinel(限流熔断)
- **认证授权**:Spring Security + JWT(无状态令牌,网关统一鉴权)
- **持久层**:MySQL + MyBatis-Plus
- **缓存**:Redis(商品缓存、购物车、会话、热点数据)
- **搜索**:Elasticsearch(商品全文检索)
- **消息队列**:RabbitMQ(订单异步、库存扣减、通知推送)
- **第三方集成**:支付宝/微信支付(沙箱)

### 前端
- **框架**:Vue 3 + Vite
- **UI 库**:Element Plus
- **前后端模式**:完全分离,后端只提供 REST API

## 微服务模块规划

```
ugomall-parent/                  # 父 POM,统一依赖版本
ugomall-common/              # 公共组件:工具类、统一响应、异常、常量
ugomall-gateway/             # API 网关(路由、鉴权、限流)
ugomall-auth/                # 认证服务(登录、JWT 签发)
ugomall-user/                # 用户服务(注册、资料、地址)
ugomall-product/             # 商品服务(SPU/SKU、分类、品牌)
ugomall-search/              # 搜索服务(ES 索引、检索)
ugomall-cart/                # 购物车服务(Redis 存储)
ugomall-order/               # 订单服务(下单、查询、状态机)
ugomall-payment/             # 支付服务(支付宝/微信沙箱)
ugomall-stock/               # 库存服务(扣减、回滚)
ugomall-coupon/              # 优惠券/营销服务
ugomall-admin/               # 后台管理
```

## 关键架构约定

- **服务间通信**:同步用 OpenFeign,异步用 MQ;严禁服务间直接连对方数据库。
- **统一返回格式**:所有 Controller 返回 `Result<T>`(放在 `ugomall-common`),前端依赖固定结构。
- **网关聚合鉴权**:JWT 在网关解析,下游服务通过请求头拿到 `userId`,业务服务不再独立校验令牌。
- **库存与订单一致性**:下单走 MQ + 本地消息表 / Seata,避免分布式事务直接卡在主流程。
- **搜索数据同步**:商品写入后通过 MQ 异步同步到 ES,主库与索引最终一致。
- **缓存策略**:读多写少的商品详情用 Redis + 布隆过滤器防穿透;库存扣减用 Redis Lua 脚本保证原子性。

## 常用命令

```bash
# 全量构建(在项目根目录)
mvn clean install -DskipTests

# 构建单个微服务及其依赖
mvn -pl ugomall-product -am clean package

# 启动单个服务(需先启动 Nacos/MySQL/Redis)
mvn -pl ugomall-product spring-boot:run

# 运行单个测试类
mvn -pl ugomall-product test -Dtest=ProductServiceTest

# 运行单个测试方法
mvn -pl ugomall-product test -Dtest=ProductServiceTest#testCreateProduct

# 前端(在前端工程目录)
npm install
npm run dev      # 开发服务器
npm run build    # 生产构建
```

## 开发顺序建议

1. **基础设施先行**:父 POM、common 模块、Nacos/MySQL/Redis 本地 docker-compose
2. **网关 + 认证**:打通登录链路与 JWT 校验
3. **核心域服务**:用户 → 商品 → 购物车 → 订单 → 支付(按依赖顺序)
4. **配套能力**:搜索(ES)、库存、优惠券
5. **前端**:与后端 API 同步推进,先打通登录、商品列表、下单主链路

## 当前进度

- [x] 父 POM 统一依赖与版本
- [x] common 公共模块(统一响应、错误码、业务异常、全局异常处理、分页、JWT 工具)
- [x] 本地中间件 docker-compose(MySQL / Redis / Nacos / RabbitMQ / ES / Kibana)
- [x] gateway 网关(路由、JWT 全局鉴权过滤器)
- [x] auth 认证服务(登录、注册、刷新令牌、登出)
- [ ] user 用户服务
- [ ] product 商品服务
- [ ] cart 购物车
- [ ] order 订单
- [ ] payment 支付
- [ ] stock 库存
- [ ] coupon 优惠券
- [ ] search 搜索
- [ ] 前端工程
