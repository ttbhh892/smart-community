# 智慧社区本地数据库

项目使用 MySQL 8，数据库名为 `smart_community`。默认配置已改为连接本机数据库，不再默认连接共享云数据库。

## 使用 Docker 启动（推荐）

在 `SmartCommunity-Back` 目录执行：

```powershell
docker compose up -d mysql
docker compose ps
```

MySQL 健康后启动 Spring Boot：

```powershell
.\mvnw.cmd spring-boot:run
```

首次启动时：

- Hibernate `ddl-auto=update` 根据现有实体补齐原项目基础表；
- Flyway 按 `V1` 到 `V4` 执行居民生态功能迁移；
- 数据保存在 Docker 卷 `smart-community-mysql-data`，重启容器不会丢失。

默认本地开发参数：

| 配置 | 值 |
| --- | --- |
| 地址 | `localhost:3306` |
| 数据库 | `smart_community` |
| 普通用户 | `smart_community` |
| 普通用户密码 | `smart_community` |

这些凭据只用于本机开发，不应部署到公网环境。

## 不使用 Docker

在本机安装 MySQL 8，然后执行：

```sql
CREATE DATABASE smart_community
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER 'smart_community'@'localhost' IDENTIFIED BY 'smart_community';
GRANT ALL PRIVILEGES ON smart_community.* TO 'smart_community'@'localhost';
FLUSH PRIVILEGES;
```

随后启动后端即可自动建表和执行迁移。

## 使用自定义数据库配置

无需改代码，可在启动前设置环境变量：

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/smart_community?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8'
$env:DB_USERNAME='smart_community'
$env:DB_PASSWORD='your-password'
$env:JPA_DDL_AUTO='update'
.\mvnw.cmd spring-boot:run
```

部署环境建议将 `JPA_DDL_AUTO` 设为 `validate`，并只通过审核后的 Flyway 脚本变更表结构。

## 从共享库迁移已有数据

如果只需要独立开发环境，建议使用空库启动并重新注册测试账号。若必须保留共享库数据，应由数据库所有者导出脱敏后的备份，再导入本地库：

```powershell
mysql -u smart_community -p smart_community < sanitized-backup.sql
```

不要把真实居民手机号、密码、云数据库密码或未脱敏业务数据提交到 Git。
