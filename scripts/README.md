# scripts 使用说明

最后更新：2026-05-11

本目录用于放置本地开发/联调辅助脚本。

## 1) `start-service.ps1`

作用：
- 以后台进程方式启动一个 Spring Boot 可执行 JAR。
- 自动重定向标准输出和错误输出到指定日志文件。

参数：
- `-JarPath`：JAR 绝对路径（必填）
- `-WorkingDirectory`：运行目录（必填）
- `-StdoutLog`：标准输出日志文件路径（必填）
- `-StderrLog`：错误输出日志文件路径（必填）

使用示例：

```powershell
powershell -ExecutionPolicy Bypass -File scripts\start-service.ps1 `
  -JarPath E:\AI-Codes\IDEA\Ugomall\ugomall-user\target\ugomall-user.jar `
  -WorkingDirectory E:\AI-Codes\IDEA\Ugomall\ugomall-user `
  -StdoutLog E:\AI-Codes\IDEA\Ugomall\ugomall-user\target\user.out.log `
  -StderrLog E:\AI-Codes\IDEA\Ugomall\ugomall-user\target\user.err.log
```

注意：
- 脚本内部会设置 `UGOMALL_JWT_SECRET=abcdefghijklmnopqrstuvwxyz123456`。
- 若你本地服务统一使用其他 JWT 密钥，请先确认不会与当前联调环境冲突。

## 2) `start-user.cmd`

作用：
- 一键调用 `start-service.ps1` 启动 `ugomall-user` 的 JAR（已内置路径）。

使用方法：

```cmd
scripts\start-user.cmd
```

前置条件：
- `ugomall-user\target\ugomall-user.jar` 已存在（先执行打包）。
- 脚本内硬编码路径与当前仓库路径一致。

## 3) `smoke-test.ps1`

作用：
- 通过网关自动执行一轮全链路冒烟验证：
  - `register -> login -> refresh`
  - `product -> cart -> order -> payment`
  - `logout -> 黑名单拦截(401)`
- 成功时输出汇总结果（文本或 JSON）。

参数：
- `-GatewayBaseUrl`：网关地址，默认 `http://127.0.0.1:8000`
- `-Password`：注册测试用户密码，默认 `abc12345`
- `-PaymentChannel`：支付渠道，默认 `ALIPAY`
- `-OutputJson`：开启后输出 JSON 结果

常用命令：

```powershell
powershell -ExecutionPolicy Bypass -File scripts\smoke-test.ps1 -OutputJson
```

```powershell
powershell -ExecutionPolicy Bypass -File scripts\smoke-test.ps1 `
  -GatewayBaseUrl http://127.0.0.1:8000 `
  -Password abc12345 `
  -PaymentChannel ALIPAY `
  -OutputJson
```

前置条件：
- `UserApplication/AuthApplication/GatewayApplication/ProductApplication/CartApplication/OrderApplication/PaymentApplication` 已启动。
- MySQL/Redis/Nacos 等基础依赖可用。
