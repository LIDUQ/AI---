# “基金收益预测与管理工具”功能移植实施计划

## 1. 引言

本计划基于 `proj_analysis.md` 的分析结论，为将 `real-time-fund` 项目的核心前端功能移植到 `fund-frontend` 项目制定详细的实施步骤。计划涵盖需求梳理、页面/组件结构设计、技术方案、文件变更清单及验证用例，旨在为开发工作提供清晰的指引。

## 2. 需求梳理与页面/组件结构

我们将参考仓库的功能点，映射并整合到 `fund-frontend` 现有的或新增的页面与组件中。

| 功能点 | 目标页面/组件 (fund-frontend) | 新增/增强 | 备注 |
| :--- | :--- | :--- | :--- |
| **实时估值列表** | `pages/RealTimeFund.vue` (新增) | 新增 | 主页面，承载估值列表、分组、自选等核心功能。 |
| | `components/FundValuationTable.vue` (新增) | 新增 | 估值列表核心组件，使用虚拟列表展示，包含基金代码、名称、估算涨跌幅、持仓收益等列。 |
| **分组/自选视图** | `components/FundGroupTabs.vue` (新增) | 新增 | 在 `RealTimeFund.vue` 页面顶部，用于切换“全部”、“自选”及用户自定义的分组。 |
| **刷新频率设置** | `components/RefreshSettings.vue` (新增) | 新增 | 一个小弹窗或下拉菜单，允许用户选择 5s, 10s, 30s, 60s, 300s 或手动刷新。 |
| **拖拽排序** | `components/FundValuationTable.vue` | 增强 | 在默认排序模式下，集成 `vuedraggable` 实现行拖拽排序。 |
| **重仓追踪** | `pages/FundDetail.vue` | 增强 | 在基金详情页增加一个可折叠的“前十大重仓股”区域，调用后端接口获取数据。 |
| **导入/导出** | `pages/Settings.vue` (新增或增强) | 新增 | 提供“导入配置 (JSON)”和“导出配置 (JSON)”按钮。 |
| **主题切换** | `components/layout/MainLayout.vue` | 增强 | 复用或增强现有的暗色模式开关逻辑，确保新组件适配主题。 |
| **持仓/交易记录**| `pages/Holdings.vue` | 增强 | 在现有持仓管理基础上，增加“交易记录”标签页或弹窗，并预留“定投计划”入口。 |
| **定投计划** | `pages/Holdings.vue` (或新增 `DcaPlan.vue`) | 新增 | 预留功能入口，初期可仅做界面，逻辑后续实现。 |

## 3. 技术方案

### 3.1. API 对接

- **统一网关**：所有数据请求严格通过 `api/http.ts` 中封装的 Axios 实例发出，目标为后端 API 网关 (`/api/v1/...`)。**禁止任何形式的前端直连第三方数据源**。
- **接口适配**：
    - **实时估值与排行**：主要依赖 `/api/v1/fund-data/funds/rankings` 接口。前端通过轮询该接口（根据用户设置的刷新频率）来获取最新的估值、涨跌幅等数据，并更新视图。
    - **重仓追踪**：调用 `/api/v1/fund-data/funds/{code}` 接口。**需与后端确认**，该接口的响应体中是否包含 `top10Holdings` 字段。若暂缺，前端应优雅处理，可以隐藏该模块或显示占位信息（“重仓数据暂未提供”）。
    - **用户配置同步**：自选列表、分组信息、拖拽顺序、刷新频率等个性化配置，初期使用 `localStorage` 存取。为保证后续云同步，需设计统一的数据结构，并预留后端接口 `/api/v1/account/preferences` 或 `/api/v1/user/configs`（`GET`/`PUT`）用于读写这些配置。

### 3.2. 状态与持久化

- **状态管理 (Pinia)**：
    - 创建 `stores/fund.ts` 来管理基金列表、分组、自选基金代码、排序设置、刷新频率等核心状态。
    - `fund.ts` store 初始化时，尝试从 `localStorage` 加载持久化的用户配置。
    - 任何对配置的修改（如添加自选、拖拽排序、更改刷新频率）都应通过 Pinia 的 action 完成，并在 action 内部同步更新到 `localStorage`。
- **本地持久化 (localStorage)**：
    - **键空间**：所有与此功能相关的本地存储项，使用统一前缀，如 `fund_realtime_config`。
    - **数据结构**：将所有配置（自选、分组、排序等）存储在一个大的 JSON 对象中，便于整体导入/导出和未来的接口同步。
    ```json
    {
      "version": "1.0",
      "favorites": ["001186", "161725"],
      "groups": [
        { "id": "g1", "name": "科技", "funds": ["001186"] },
        { "id": "g2", "name": "消费", "funds": ["161725"] }
      ],
      "order": ["161725", "001186"],
      "refreshRate": 30, // seconds
      "theme": "dark"
    }
    ```
    - **过期策略**：用户配置数据通常不过期，但与接口相关的缓存（如排行榜数据）应遵循前端软缓存的 TTL 策略。

### 3.3. 性能优化

- **请求防抖/节流**：
    - 轮询刷新接口的操作使用 `setInterval` 结合 `setTimeout` 实现节流，确保同一时间只有一个刷新请求在进行。在手动刷新或切换分组时，应清除并重启定时器。
    - 搜索等用户输入操作，继续使用 `utils/debounce.ts` (300ms)。
- **软缓存与请求去重**：
    - 复用 `utils/cache.ts` 中的 `cachedRequest` 机制。`rankings` 接口的前端缓存 TTL 可设置为 30-60 秒，避免在用户设置的极短刷新周期（如5秒）内频繁冲击后端。
- **虚拟列表**：
    - 强制在 `FundValuationTable.vue` 中使用 `VirtualList.vue` 组件或 Element Plus 的 `el-table-v2`（若更适用）。
    - 需实现固定行高，并提供一个合理的 `buffer` 数量（如上下各 5-10 条），以保证滚动体验流畅。
- **路由按需加载**：
    - 新增的 `RealTimeFund.vue` 和 `Settings.vue` 页面，必须在 `router/index.ts` 中使用动态 `import()` 进行注册。

### 3.4. 组件化开发

- **组件粒度**：严格遵循**每组件 100–300 行**代码的建议。若组件逻辑（`<script setup>` 部分）或模板（`<template>` 部分）过于复杂，应立即拆分为更小的、单一职责的子组件。
- **拖拽实现 (Drag-and-Drop)**：
    - 使用社区成熟的 `vuedraggable` 库，它与 Vue3 兼容性良好，并能很好地集成到 Element Plus 的表格或自定义列表中。
    - 拖拽结束后，`vuedraggable` 会触发 `end` 事件，在此事件回调中更新 Pinia store 中的基金顺序 `order` 数组，并同步到 `localStorage`。
- **行情标签 (`QuoteTag.vue`)**：增强现有的 `QuoteTag.vue`，使其颜色策略（红/绿）可配置或根据正负值自动判断，并确保样式在明暗主题下均表现良好。
- **基金卡片 (`FundCard.vue`)**：根据新需求扩展 `FundCard` 或创建新的卡片组件，以容纳估算净值、持仓收益等更多字段。

## 4. 变更文件列表

### 新增文件

- `src/pages/RealTimeFund.vue`
- `src/components/FundValuationTable.vue`
- `src/components/FundGroupTabs.vue`
- `src/components/RefreshSettings.vue`
- `src/pages/Settings.vue` (如果尚不存在)
- `src/stores/fund.ts`

### 修改文件

- `src/router/index.ts` (添加新页面的路由配置)
- `src/pages/FundDetail.vue` (增加重仓追踪模块)
- `src/pages/Holdings.vue` (增加交易记录与定投计划入口)
- `src/components/layout/MainLayout.vue` (在导航菜单中添加入口)
- `src/api/modules/fundData.ts` (可能需要调整 `rankings` 接口的参数或返回类型)
- `src/api/modules/account.ts` (预留 `preferences` 或 `configs` 的接口函数)
- `README.md` (更新功能说明和开发指引)

## 5. 验证用例

| 场景 | 预期行为 |
| :--- | :--- |
| **正常场景** | |
| 首次进入 `RealTimeFund` 页面 | 成功拉取默认排行数据，列表正常渲染。 |
| 切换自选/分组 | 列表内容正确过滤，刷新请求的参数随之变更。 |
| 拖拽排序 | 拖拽后列表顺序立即更新，刷新页面后顺序保持不变。 |
| 修改刷新频率 | 轮询请求的间隔符合用户设定。 |
| 导入/导出 | 导出的 JSON 文件内容正确，导入后配置（自选、分组、排序等）恢复。 |
| **异常场景** | |
| 接口请求失败 | 列表区域显示错误提示（如“数据加载失败，请稍后重试”），轮询暂时停止，手动刷新可再次触发。 |
| 离线模式 | 应用可以正常打开，并显示上一次 `localStorage` 中缓存的配置和数据。 |
| 缓存过期 | 刷新时应能从后端获取最新数据，而不是一直使用旧缓存。 |
| 导入格式错误的 JSON | 提示用户“文件格式错误，导入失败”，应用状态不应被破坏。 |
| 后端缺少重仓字段 | `FundDetail` 页面不显示重仓模块或显示占位提示，页面不应报错崩溃。 |
| **数据一致性** | |
| 拖拽排序持久化 | 在 A 设备上拖拽排序后，（未来通过云同步）在 B 设备上应看到相同的顺序。 |
| 导入导出一致性 | 导出的配置，在未作任何修改的情况下，导入后应用状态应与导出前完全一致。 |

---
本计划为第一阶段（SOP）的产出，后续开发应严格遵循此计划执行。在开发过程中遇到的具体技术细节问题，可根据实际情况进行微调，但核心的技术方案与适配原则不应轻易变更。