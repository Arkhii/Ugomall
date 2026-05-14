# Repository Guidelines

## 强制开发原则（必须遵守）

1. 本项目开发必须优先遵循已确定的架构设计与技术选型，不得擅自变更。
2. 不得因报错、环境配置问题、软硬件支持问题、依赖安装问题或本地运行问题而降低技术标准或替换既定技术路线。
3. 出现上述问题时，处理原则是排查并修复问题本身（配置、代码、依赖、环境），而不是回退架构或降级技术方案。
4. 任何确需调整架构或技术选型的情况，必须先形成变更说明，并经项目负责人 Arkhi 明确批准后方可执行。
5. 终端能力边界必须严格遵守：优先在终端完成代码修改、测试与短命令验证；涉及长期驻留进程、GUI 工具操作或跨会话稳定运行环境，不视为终端内可稳定完成项。
6. 对超出终端能力边界的事项，必须明确告知并提供可执行的外部工具操作步骤（如 IDEA、VSCode、Postman、Navicat、MySQL 客户端、Docker Desktop），不得假设已在终端内完成。
开发者：Arkhi

## 项目结构与模块组织
本仓库是 Maven 多模块后端项目，根目录 `pom.xml` 统一管理依赖与版本。
- `ugomall-common`：公共能力（统一返回、异常、JWT、分页、常量）。
- `ugomall-gateway`：网关服务（路由、鉴权过滤、限流相关）。
- `ugomall-auth`：认证服务（登录、令牌签发与刷新）。

代码位于 `*/src/main/java/com/ugomall/...`，配置位于 `*/src/main/resources/`。本地中间件与初始化脚本位于 `docker/`。

## 构建、测试与本地运行命令
在仓库根目录执行：
- `mvn clean install -DskipTests`：全量构建（跳过测试）。
- `mvn clean install`：全量构建并执行测试。
- `mvn -pl ugomall-gateway -am spring-boot:run`：启动网关及其依赖模块。
- `mvn -pl ugomall-auth -am spring-boot:run`：启动认证服务及其依赖模块。
- `docker compose -f docker/docker-compose.yml up -d`：启动本地依赖（MySQL/Redis/Nacos/RabbitMQ/ES/Kibana）。
- `docker compose -f docker/docker-compose.yml down`：停止本地依赖。

## 代码风格与命名规范
- Java 17，UTF-8，4 空格缩进。
- 包名全小写：`com.ugomall.<module>`。
- 类命名遵循职责后缀：`*Controller`、`*Service`、`*Config`、`*Properties`、`*Request`、`*Response`。
- 接口响应优先复用 `ugomall-common` 的 `Result<T>` 与统一异常。
- `ugomall-gateway` 基于 WebFlux，避免引入 `spring-boot-starter-web`。

## 测试规范
使用 `spring-boot-starter-test`（JUnit 5）。测试目录为 `src/test/java`，包结构与生产代码一致。
- 单元测试命名：`*Test`（如 `AuthServiceTest`）。
- 集成测试命名：`*IT`（涉及外部依赖时使用）。
- 运行方式：`mvn test` 或 `mvn -pl ugomall-auth test`。

## 提交与合并请求规范
当前工作区不包含 `.git` 历史，建议采用 Conventional Commits：`feat:`、`fix:`、`refactor:`、`test:`、`docs:`。
PR 建议包含：
- 变更范围与影响模块；
- 关联任务/Issue；
- 配置变更说明（如 `application.yml`、Nacos 键、端口）；
- 验证记录（执行命令与关键结果）；
- 涉及接口变更时附示例请求/响应。

## 安全与配置建议
不要提交密钥、令牌或真实生产凭据。环境差异配置优先放在 Nacos 或本地覆盖文件，日志中避免输出 JWT 与敏感用户标识。


---

## 项目进度快照（持续更新）

最后更新：2026-05-11
负责人：Arkhi

### 当前阶段结论
- 已完成：`user/auth/gateway/product/cart/order/payment` 七模块本地联调打通（网关口全链路）
- 已完成：认证链路验证 `register -> login -> refresh -> logout -> blacklist(401)`
- 已完成：业务主链路验证 `product -> cart -> order -> payment`（支付成功后订单状态回写）
- 已完成：自动化测试补齐（`AuthServiceTest`、`UserServiceTest`、`AuthFlowIT`）
- 已完成：可复跑联调脚本 `scripts/smoke-test.ps1`（支持 JSON 输出）
- 仍待推进：后续业务模块（`stock/coupon/search`）与更完整回归测试矩阵

### 已落地能力（代码）
- `ugomall-user`
  - 建表：`t_user`
  - 标准链路：`Entity -> Mapper(BaseMapper) -> Service(IService+Impl) -> Controller`
  - 接口：
    - `GET /internal/users/by-username`
    - `POST /internal/users/register`
  - 默认初始化账号：`admin/123456`、`demo/123456`
- `ugomall-auth`
  - 接口：
    - `POST /auth/login`
    - `POST /auth/register`
    - `POST /auth/refresh`
    - `POST /auth/logout`
  - Redis 策略：
    - refresh token 会话（按 userId）
    - access token 黑名单（退出登录后写入，按 token 指纹+TTL）
  - 测试：
    - `AuthServiceTest`（单测）
    - `AuthFlowIT`（控制器流程集成测试，已禁用 Nacos 依赖）
- `ugomall-gateway`
  - JWT 校验通过后增加 Redis 黑名单校验，命中返回 401
- `ugomall-common`
  - JWT secret 改为必须外部注入，并增加非空与长度校验（>=32 bytes）
- `scripts`
  - `smoke-test.ps1`：一键冒烟（认证链路 + 业务主链路 + 登出后 401 校验）
  - `README.md`：脚本用途与使用方法

### 关键变更文件
- `ugomall-user/src/main/java/com/ugomall/user/entity/UserEntity.java`
- `ugomall-user/src/main/java/com/ugomall/user/mapper/UserMapper.java`
- `ugomall-user/src/main/java/com/ugomall/user/service/UserService.java`
- `ugomall-user/src/main/java/com/ugomall/user/service/impl/UserServiceImpl.java`
- `ugomall-user/src/main/java/com/ugomall/user/controller/InternalUserController.java`
- `ugomall-auth/src/main/java/com/ugomall/auth/service/AuthService.java`
- `ugomall-auth/src/main/java/com/ugomall/auth/controller/AuthController.java`
- `ugomall-auth/src/main/java/com/ugomall/auth/client/UserClient.java`
- `ugomall-gateway/src/main/java/com/ugomall/gateway/filter/JwtAuthGlobalFilter.java`
- `ugomall-common/src/main/java/com/ugomall/common/jwt/JwtUtils.java`
- `ugomall-common/src/main/java/com/ugomall/common/jwt/JwtProperties.java`
- `ugomall-auth/src/main/resources/application.yml`
- `ugomall-gateway/src/main/resources/application.yml`
- `ugomall-auth/src/test/java/com/ugomall/auth/controller/AuthFlowIT.java`
- `ugomall-auth/src/test/resources/bootstrap.yml`
- `scripts/smoke-test.ps1`
- `scripts/README.md`
- `项目本地密码清单.md`

### 当前阻塞点
- 终端内长期后台拉服务不稳定，默认由 IDEA 手动启动各微服务进行联调。
- 无代码级阻塞；当前可继续推进后续模块开发与测试补齐。

### 下次开工直接执行（无需重复确认）
1. 启动依赖（优先 Docker）：`docker compose -f docker/docker-compose.yml up -d`
2. 在 IDEA 启动服务：`user -> auth -> gateway -> product -> cart -> order -> payment`
3. 执行冒烟：`powershell -ExecutionPolicy Bypass -File scripts\smoke-test.ps1 -OutputJson`
4. 进入下一阶段主线：`stock -> coupon -> search`（保持“开发即测试”）
5. 每完成一个模块，补齐对应 `*Test/*IT`，并更新 `项目本地密码清单.md` 与本快照

### 会话约定
- 默认自动执行改动，不逐步询问。
- 文件编码统一 UTF-8（无 BOM）。
- 默认以 `UGOMALL_JWT_SECRET=abcdefghijklmnopqrstuvwxyz123456` 作为本地联调一致值（auth/gateway/脚本保持一致）。

---
