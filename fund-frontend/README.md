# fund-frontend

基金收益预测与管理工具前端应用，基于 **Vue 3 + TypeScript + Vite + Element Plus**，对接后端 `/api/v1` 接口（fund-backend），覆盖登录、首页总览、基金搜索与详情、排行、持仓管理、盈亏分析、收益预测、提醒设置等功能。

## 1. 安装与运行

### 1.1 安装依赖

```bash
cd fund-frontend
pnpm install
```

> 也可以使用 `npm install`，但推荐使用 pnpm 以获得更好的安装和缓存体验。

### 1.2 启动开发环境

默认使用 `VITE_API_BASE=http://localhost:8080/api/v1`，对应本地 fund-backend 运行在 8080 端口：

```bash
# 保证 fund-backend 已在本地 8080 端口启动
# 例如：java -jar app-boot/target/app-boot-0.0.1-SNAPSHOT.jar

cd fund-frontend
pnpm dev
# 浏览器访问 http://localhost:5173
```

### 1.3 构建生产包

```bash
cd fund-frontend
pnpm build
# 打包产物位于 dist 目录
```

## 2. 环境变量与后端地址

前端通过 Vite 环境变量 `VITE_API_BASE` 配置后端 API 基地址。

### 2.1 默认配置

项目根目录提供 `.env`：

```env
VITE_API_BASE=http://localhost:8080/api/v1
```

### 2.2 不同环境下的配置示例

- **本地联调（默认）**：
  - fund-backend 跑在本机 `http://localhost:8080`
  - 前端 `.env` 保持：`VITE_API_BASE=http://localhost:8080/api/v1`

- **测试环境**：

  新建 `.env.test`：

  ```env
  VITE_API_BASE=https://test-your-domain.com/api/v1
  ```

  启动时指定：

  ```bash
  pnpm dev --mode test
  # 或构建：
  pnpm build --mode test
  ```

- **生产环境**：

  新建 `.env.production`：

  ```env
  VITE_API_BASE=https://prod-your-domain.com/api/v1
  ```

  然后执行：

  ```bash
  pnpm build --mode production
  ```

## 3. 鉴权与 Token 说明

### 3.1 登录接口

前端通过接口 `POST /account/auth/login` 获取后端签发的 JWT：

- 请求地址（带上 `VITE_API_BASE` 后）：`{VITE_API_BASE}/account/auth/login`
- 响应结构（后端 ApiResponse 包裹）：

  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "userId": 1,
      "username": "demo",
      "displayName": "Demo 用户",
      "token": "<jwt-token>"
    }
  }
  ```

前端会自动：

1. 将 `data.token` 写入 `localStorage`，key 为 **`FUND_AUTH_TOKEN`**；
2. 使用 Pinia 全局存储 token 和用户信息；
3. 在所有 Axios 请求中自动附加 `Authorization: Bearer <token>` 请求头。

### 3.2 模拟登录

如果后端暂未开放真实登录校验（或你只是想快速看前端效果），登录页提供 **「模拟登录」** 按钮：

- 点击后会写入一个伪造 token `mock-token` 到 `localStorage.FUND_AUTH_TOKEN`；
- 同时在 Pinia 中写入一个模拟用户；
- 随后自动跳转到首页。

> 若你希望直接手动设置 token，也可以在浏览器控制台中执行：
>
> ```js
> localStorage.setItem('FUND_AUTH_TOKEN', '<your-jwt-token>')
> ```
>
> 然后刷新页面即可。

## 4. 暗色模式切换说明

前端内置了简单的暗色模式开关：

- 顶部导航右侧有一个 **暗色/明亮** 开关；
- 开关状态存储在 `localStorage.FUND_DARK_MODE` 中：
  - `"1"` 表示暗色模式；
  - 其他值或缺省表示明亮模式；
- 切换时会在 `<html>` 标签上添加或移除 `dark` 类名：
  - `.dark body { ... }` 中定义了基础背景与文字颜色；
  - 同时对部分 Element Plus 组件（卡片、主内容区）做了简易深色适配。

如需进一步自定义暗色主题，可以在 `src/style.css` 中扩展 `.dark` 相关样式，或按 Element Plus 官方文档接入完整的暗色主题方案。

## 5. 主要功能与路由对应关系

| 路由                    | 页面                  | 主要接口                                                                         |
|-------------------------|-----------------------|----------------------------------------------------------------------------------|
| `/login`                | 登录页                | `POST /account/auth/login`                                                      |
| `/`                     | 首页 Home             | `GET /account/home`                                                             |
| `/realtime-fund`        | 实时估值 RealTimeFund | `GET /fund-data/funds/rankings`（轮询 + 软缓存，用于实时估值列表、自选与分组视图） |
| `/funds`                | 基金列表/搜索         | `GET /fund-data/funds/search`、`/search/history`、`/search/hot`                |
| `/funds/:code`          | 基金详情              | `GET /fund-data/funds/{code}`、`/{code}/history-prices`、`/watchlist` 系列     |
| `/rankings`             | 基金排行              | `GET /fund-data/funds/rankings`（前端提示“排行数据缓存约 30 分钟”）            |
| `/holdings`             | 持仓列表与维护        | `/portfolio/holdings` 增删改查、`/history`、`/batch-import`、`/refresh` 等      |
| `/analytics`            | 盈亏总览与结构分析    | `/analytics/overview`、`/structure-analysis`、`/reports`、`/reports/generate`   |
| `/prediction`           | 收益预测              | `POST /predictions/tasks`、`GET /predictions/tasks/{id}`                        |
| `/notification`         | 提醒设置与记录        | `/notification/settings`、`/notification/records`                               |
| `/settings`             | 设置 Settings         | 主题开关、本地配置导入导出、实时估值刷新频率等个性化设置                      |

所有受保护路由均需要已登录（存在有效 `FUND_AUTH_TOKEN`），否则会被路由守卫重定向到 `/login`。

## 6. 性能与交互优化点

- **Axios 超时与错误提示**：
  - 统一设置超时为 3 秒；
  - 使用 Element Plus `ElMessage` 进行错误 Toast，避免页面白屏。
- **前端软缓存与请求去重**（`src/utils/cache.ts`）：
  - `searchFunds`、`fetchFundDetail`、`fetchRankings` 等使用 `cachedRequest` 做 30–60 秒级的前端软缓存；
  - 同一 key 在缓存未过期或请求进行中时不会重复发起请求，降低后端压力。
- **搜索输入防抖**：
  - 搜索组件 `SearchBar` 使用 `utils/debounce` 对输入进行 **300ms 防抖**；
  - 有效避免连续输入导致的高频请求。
- **列表虚拟滚动**：
  - 封装 `VirtualList` 组件，对基金搜索结果与基金排行列表使用简易虚拟列表；
  - 通过固定行高 + 滚动计算，仅渲染可视区域条目，提升长列表性能。

## 7. 目录结构（关键部分）

```text
fund-frontend/
  .env                      # 默认开发环境 API 基地址
  README.md                 # 使用说明（当前文件）
  index.html
  package.json
  vite.config.ts
  tsconfig.app.json
  src/
    main.ts                 # 应用入口，注册 Pinia、Router、Element Plus
    App.vue                 # 根组件，只包含 <router-view />
    style.css               # 全局样式，含暗色模式基础样式

    router/
      index.ts             # Vue Router 配置，路由守卫（鉴权）+ 按需加载

    stores/
      auth.ts              # 认证与主题状态（token、用户信息、暗色模式）

    api/
      http.ts              # Axios 实例，封装 ApiResponse 解析
      modules/
        account.ts         # 登录、首页总览
        fundData.ts        # 基金搜索、详情、历史净值、排行、自选
        portfolio.ts       # 持仓增删改查、批量导入、分类/平台聚合
        analytics.ts       # 盈亏总览、结构分析、报告
        prediction.ts      # 预测任务提交与查询
        notification.ts    # 提醒设置与提醒记录

    utils/
      debounce.ts          # 通用防抖函数
      cache.ts             # 简易软缓存 + 请求去重

    components/
      SearchBar.vue        # 搜索输入，内置 300ms 防抖
      FundCard.vue         # 基金卡片展示
      QuoteTag.vue         # 涨跌幅彩色标签
      HoldingForm.vue      # 持仓新增/编辑表单
      VirtualList.vue      # 简单虚拟列表组件
      layout/
        MainLayout.vue     # 应用主布局（顶部导航 + 暗色切换）

    pages/
      Login/LoginPage.vue              # 登录 / 模拟登录
      Home/HomePage.vue                # 持仓总览 + 热点基金 + 风险提示
      Funds/FundsPage.vue              # 基金搜索 + 搜索历史/热门搜索
      FundDetail/FundDetailPage.vue    # 基金详情 + 自选操作 + 合规提示
      Rankings/RankingsPage.vue        # 基金排行（含缓存说明）
      Holdings/HoldingsPage.vue        # 持仓管理、批量导入、历史恢复
      Analytics/AnalyticsPage.vue      # 盈亏总览、结构分析、报告列表/生成
      Prediction/PredictionPage.vue    # 收益预测任务提交与结果展示
      Notification/NotificationPage.vue# 提醒设置与提醒记录
```

---

如你在接入自己的后端环境时遇到接口路径或字段不一致的问题，可以告诉我后端实际返回结构，我可以进一步帮你调整前端适配逻辑和类型定义。 
