# 本地中间件环境

本目录用于一键拉起开发所需的全部中间件,生产部署不要用这里的配置。

## 启动 / 停止

```bash
# 在项目根目录执行
docker compose -f docker/docker-compose.yml up -d
docker compose -f docker/docker-compose.yml down
```

## 默认账号与端口

| 服务 | 端口 | 账号 | 密码 |
| --- | --- | --- | --- |
| MySQL | 3306 | root | root123456 |
| Redis | 6379 | - | redis123456 |
| Nacos 控制台 | http://localhost:8848/nacos | nacos | nacos |
| RabbitMQ 控制台 | http://localhost:15672 | ugomall | ugomall123456 |
| Elasticsearch | http://localhost:9200 | 已关闭安全 | - |
| Kibana | http://localhost:5601 | - | - |

## 数据持久化

所有数据卷都挂载在 `docker/data/` 下,该目录已加入 `.gitignore`。
要彻底重置环境,执行 `docker compose down -v` 后删除 `docker/data/` 即可。

## 数据库

MySQL 容器首次启动会自动执行 `mysql/init/01-init-databases.sql`,
为每个微服务创建独立的数据库(用户、商品、订单、支付、库存、优惠券)。
若已经初始化过想重建,需要删除 `docker/data/mysql/` 目录后重启容器。
