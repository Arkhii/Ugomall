-- 初始化各微服务独立数据库
-- 容器首次启动时由 MySQL 自动执行(放置于 /docker-entrypoint-initdb.d)
-- 编码统一 utf8mb4,排序规则 utf8mb4_unicode_ci

CREATE DATABASE IF NOT EXISTS `ugomall_user`     DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `ugomall_product`  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `ugomall_order`    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `ugomall_payment`  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `ugomall_stock`    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS `ugomall_coupon`   DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Nacos 单机模式默认用内嵌 derby,如未来要切到 MySQL 持久化,再额外建 nacos_config 库。
