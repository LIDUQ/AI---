# 基金收益预测与管理工具后端 - fund-backend

本项目是“基金收益预测与管理工具”的后端服务，基于 Spring Boot 3、Java 17 构建，并采用领域驱动设计（DDD）的**模块化单体架构**。

## 环境与配置

项目支持两种主要的运行环境，通过 Spring Profiles 进行切换：

- **dev (开发环境)**: 默认激活。使用 H2 内存数据库，禁用 Redis，所有外部服务（如基金数据、OCR）均由本地 Mock 适配器模拟。
- **prod (生产环境)**: 需要显式激活。连接真实的 MySQL 与 Redis，并启用对接外部服务的真实 HTTP 客户端。

### 环境要求

- JDK 17+
- Maven 3.6+
- (可选) MySQL 8.x
- (可选) Redis

### 如何开启 TiantianFund 数据源

基金数据上下文（FundData）通过可配置的远程适配器 `FundDataClient` 接入外部数据源，目前支持：

- `tiantian`：天天基金 TiantianFundApi（生产默认）
- `mock`：本地 JSON / 内存模拟（开发默认）
- `alipay`：预留支付宝数据源占位（暂未实现真实调用）

核心配置项位于 `app-boot` 模块的 `application.yml` 中：

```yaml
fund:
  datasource:
    provider: tiantian # 可选值: tiantian | alipay | mock
    tt:
      base-url: https://tiantian-fund-api.example # TiantianFund API 网关地址
```

#### 1. 开发环境运行

开发环境默认使用 `mock` 数据源，不访问外网。如需在本地联调 TiantianFundApi，可修改 `application-dev.yml`：

```yaml
fund:
  datasource:
    provider: tiantian # 将 mock 改为 tiantian
    tt:
      # 配置为你的本地 TiantianFundApi 实例地址，例如 Node.js 版 API 服务
      base-url: ${FUND_DATASOURCE_TT_BASE_URL:http://localhost:3000} 
```

或通过环境变量覆盖：

```bash
export FUND_DATASOURCE_PROVIDER=tiantian
export FUND_DATASOURCE_TT_BASE_URL=http://localhost:3000
# 然后正常启动服务
java -jar app-boot/target/app-boot-*.jar
```

#### 2. 生产环境运行

生产环境默认使用 `tiantian` 数据源，只需通过环境变量配置真实的 TiantianFundApi 网关地址即可：

```bash
export FUND_DATASOURCE_PROVIDER=tiantian
export FUND_DATASOURCE_TT_BASE_URL=https://your-ttfund-api-host
```

### 缓存 TTL 策略（Redis）

在生产环境中（`prod` profile），Spring Cache 使用 Redis 并通过 `CacheConfig.java` 为不同 CacheName 配置了差异化 TTL：

- **实时估值**: `fund_realtime_quote` → **30 秒**
- **排行数据**: `fund_rankings` → **30 分钟**
- 其他未单独配置的缓存: 默认 **5 分钟**（由 `spring.cache.redis.time-to-live` 控制）

开发环境使用 `simple` 内存缓存，不区分 TTL，但业务语义与上述策略保持一致。前端展示时可提示用户：

- "估值数据约每 30 秒更新一次"
- "榜单数据约每 30 分钟更新一次"

## 编译与运行

### 编译

在项目根目录（`fund-backend/`）下执行 Maven 命令进行编译打包：

```bash
mvn -q clean package
```

编译成功后，可执行的 JAR 文件会生成在 `app-boot/target/` 目录下。

### 运行方式

#### 1. 开发模式 (dev / mock)

此模式为默认，无需任何额外配置即可快速启动，不依赖外部数据库或服务。

```bash
java -jar app-boot/target/app-boot-*.jar
```

服务启动后：
- 监听端口：`8080`
- **H2 数据库控制台**: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:funddb`, User: `sa`, Pwd: 空)

#### 2. 生产模式 (prod)

此模式需要配置 MySQL、Redis 与数据源信息，并通过环境变量激活。

```bash
# 数据库连接
export DB_HOST=your-mysql-host
export DB_PORT=3306
export DB_NAME=funddb
export DB_USERNAME=fund
export DB_PASSWORD=your-db-password

# Redis 连接
export REDIS_HOST=your-redis-host
export REDIS_PORT=6379

# JWT 密钥 (必须修改为一个长且随机的字符串)
export FUND_JWT_SECRET=a-very-long-and-random-secret-for-production

# 天天基金数据源
export FUND_DATASOURCE_PROVIDER=tiantian
export FUND_DATASOURCE_TT_BASE_URL=https://your-ttfund-api-host

# 启动服务
java -jar -Dspring.profiles.active=prod app-boot/target/app-boot-*.jar
```

## 鉴权与安全

项目使用 JWT (JSON Web Token) 进行身份认证。所有需要鉴权的接口，必须在 HTTP 请求头中添加 `Authorization: Bearer <token>`。

> **合规提示**：所有前端页面在展示基金估值、收益预测、排行榜等数据时，需醒目展示“本工具仅提供数据参考，不构成投资建议，基金投资有风险，入市需谨慎”等文案。

## 主要接口分组

- **Swagger / OpenAPI 文档**: `http://localhost:8080/swagger-ui/index.html`

### 基金数据 (FundData)
- `GET /api/v1/fund-data/funds/search` (基金搜索，内部会调用 TiantianFund 实时估值并缓存 30s)
- `GET /api/v1/fund-data/funds/{code}` (基金详情 + 实时估值)
- `GET /api/v1/fund-data/funds/{code}/history-prices` (历史净值曲线)
- `GET /api/v1/fund-data/funds/rankings` (基金排行，优先使用 TiantianFund 排行并缓存 30 分钟)
- `POST /api/v1/fund-data/funds/watchlist/{code}` (添加自选)

(其他上下文接口省略...)

## Postman 集合

项目根目录提供了一个 Postman 集合 `postman_collection.json`，可导入 Postman 直接调用各模块接口。
