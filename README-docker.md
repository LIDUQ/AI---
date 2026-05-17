# 一键 Docker 部署指南 (fund-backend + fund-frontend)

本指南将引导你使用 Docker 和 Docker Compose 一键部署基金收益预测与管理工具的前后端。

## 快速开始

### 1. 前提条件

- [Docker](https://www.docker.com/get-started)
- [Docker Compose](https://docs.docker.com/compose/install/) (V1 或 V2)

### 2. 部署

在项目根目录，执行一键部署脚本：

```bash
bash deploy.sh
```

脚本会自动完成以下操作：
1. 检查 `docker` 与 `docker-compose` (或 `docker compose`) 是否可用。
2. 如果 `.env` 文件不存在，会自动生成一份默认配置。
3. 使用 `docker compose build` 构建前端和后端镜像。
4. 使用 `docker compose up -d` 在后台启动所有服务 (MySQL, Redis, backend, frontend)。

部署成功后，你将看到访问地址与常用命令提示。

### 3. 访问

- **前端应用**: [http://localhost:8081](http://localhost:8081)
- **后端健康检查**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

### 4. 停止与清理

- **停止所有服务**：
  ```bash
  bash deploy.sh stop
  ```
- **停止并删除所有容器与网络**：
  ```bash
  bash deploy.sh down
  ```

## 配置说明

### 端口

所有可配置的端口都在根目录的 `.env` 文件中定义：

- `FRONTEND_PORT`: 前端 Nginx 映射到宿主机的端口 (默认: `8081`)。
- `BACKEND_PORT`: 后端 Spring Boot 应用映射到宿主机的端口 (默认: `8080`)。

你可以直接修改 `.env` 文件来更改这些端口。

### 环境变量

所有环境变量都在 `.env` 文件中管理，你可以根据需要进行调整。

```dotenv
# MySQL 数据库配置
MYSQL_DATABASE=funddb
MYSQL_USER=fund
MYSQL_PASSWORD=fund-password
MYSQL_ROOT_PASSWORD=fund-root

# Redis 连接信息 (容器间)
REDIS_HOST=redis
REDIS_PORT=6379

# 后端连接数据库与 Redis 的配置
DB_HOST=mysql
DB_PORT=3306
DB_NAME=${MYSQL_DATABASE}
DB_USERNAME=${MYSQL_USER}
DB_PASSWORD=${MYSQL_PASSWORD}

# JWT 密钥
FUND_JWT_SECRET=change-me-super-long-secret

# 宿主机端口映射
BACKEND_PORT=8080
FRONTEND_PORT=8081
```

**重要**：在生产环境中，请务必修改 `FUND_JWT_SECRET` 和数据库密码。

## 常见问题

### 1. 端口被占用

如果 `deploy.sh` 启动时报错，提示端口已被占用 (address already in use)，请检查 `.env` 文件中 `FRONTEND_PORT` 或 `BACKEND_PORT` 定义的端口是否已被你机器上的其他程序使用。

**解决方案**:
- 停止占用端口的程序。
- 或者，修改 `.env` 文件，将冲突的端口号改为其他未被占用的端口，然后重新运行 `bash deploy.sh`。

### 2. 镜像拉取缓慢或失败

在 `docker compose build` 过程中，可能会因为网络问题导致 `mysql:8.0`, `redis:7-alpine`, `maven:3.9-eclipse-temurin-17`, `node:20-alpine` 等基础镜像拉取缓慢或失败。

**解决方案**:
- 配置 Docker 镜像加速器。你可以参考[阿里云](https://cr.console.aliyun.com/cn-hangzhou/instances/mirrors)、[网易云](https://hub-mirror.c.163.com/)等云服务商提供的免费镜像加速服务。

### 3. 如何查看服务日志？

你可以使用 `docker compose logs` 命令查看特定服务的实时日志，这对于排查问题非常有用。

- **查看后端日志**:
  ```bash
  docker compose logs -f backend
  ```
- **查看前端 Nginx 日志**:
  ```bash
  docker compose logs -f frontend
  ```
- **查看所有服务日志**：
  ```bash
  docker compose logs -f
  ```

按 `Ctrl+C` 退出日志查看。
