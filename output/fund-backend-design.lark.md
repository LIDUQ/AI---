## 一、 背景与目标

本文档旨在为 **“基金收益预测与管理工具”**（对标“养基宝”）项目提供一套完整、清晰且可落地的后端技术方案。方案基于 PRD V1.0 版本进行设计，旨在指导后续的研发、测试与上线工作，确保项目高质量、高效率地交付。

### 1.1 核心业务目标

本项目旨在解决基金投资者在多平台持仓管理中遇到的核心痛点，提供一站式解决方案。其核心目标可高度概括为：

- **持仓统一管理**：打破各投资平台（如支付宝、天天基金等）间的数据壁垒，实现用户持仓的一站式汇总、查询与分析，彻底摆脱手动记账或频繁切换App的繁琐操作。
- **精准盈亏分析**：提供精确、自动化的盈亏计算与多维度分析，帮助用户清晰洞察其投资组合的健康度、收益来源与风险暴露，辅助其进行资产配置优化。
- **合规决策辅助**：在严格遵守监管政策的前提下，提供基于历史数据的简易收益预测与个性化智能提醒，作为投资决策的辅助参考，同时强化风险提示，避免用户产生误解。
- **极致用户体验**：通过支持OCR截图导入、Excel批量导入等便捷功能，最大限度降低用户的数据录入成本，打造轻量、高效、流畅的用户体验。

### 1.2 技术目标

为支撑上述业务目标的实现，后端技术方案需达成以下目标：

- **高可用与稳定性**：保障核心服务 99.9% 的可用性，确保数据拉取、计算、提醒等关键链路稳定可靠，能应对千人级别的并发访问。
- **数据准确与及时**：确保基金净值、持仓盈亏等核心数据的准确性，误差控制在最小范围。同时，保证行情数据、报告生成的及时性，满足用户对信息时效性的要求。
- **高扩展性与灵活性**：架构设计应具备良好的扩展性，能够灵活适配未来的功能迭代（如新增数据源、引入复杂预测模型、扩展通知渠道）和业务变化。
- **安全性与合规性**：全方位保障用户数据安全（传输、存储、访问）与个人隐私，所有功能设计与实现严格遵循金融监管与数据合规要求。
- **可观测与易维护**：建立完善的日志、监控与报警体系，确保系统状态可观测，问题可快速定位与排查，降低长期运维成本。

## 二、 整体设计

### 2.1 设计原则

- **分层与解耦**：采用经典的三层架构（接入层、应用层、数据层），并引入核心服务层处理通用能力。各模块职责清晰，通过接口与消息队列进行通信，降低耦合度，便于独立开发、测试与扩展。
- **异步化与削峰**：对于非核心、耗时较长的任务，如报表生成、收益预测、OCR识别、批量导入等，一律采用异步处理。通过消息队列（Kafka）实现削峰填谷，提升系统响应速度与吞吐量。
- **数据驱动与服务化**：将数据视为核心资产，围绕核心实体（用户、持仓、基金、盈亏）构建服务。数据接入、计算、分析等能力应抽象为独立服务，便于复用与治理。
- **合规先行**：所有功能设计，尤其是数据展示、预测和提醒部分，必须将合规性作为首要前提。风险提示、数据来源标注、免责声明等需作为强制性功能点，在架构层面予以保障。
- **拥抱开源与云原生**：优先选用成熟、稳定、社区活跃的开源组件，并考虑未来向云原生架构演进的可能性，例如使用容器化部署、服务网格等技术。

### 2.2 技术架构图

系统整体采用分层架构，清晰划分了用户端、基础设施、应用服务、核心服务及数据监控等层面，并通过API网关、消息队列等组件进行交互。

![preview](architecture_diagram.mermaid)

<callout icon="bulb" bgc="5">  
**架构解读**：  
- **接入层**：Nginx/API Gateway 作为统一入口，负责请求路由、负载均衡、SSL卸载、基础限流与部分安全防护。  
- **应用服务层**：直接面向业务功能，实现具体的业务逻辑，如持仓管理、盈亏分析等。各服务独立部署，可水平扩展。  
- **核心服务层**：提供通用的基础能力支撑，如定时任务调度、异步消息处理和分布式缓存，与具体业务逻辑解耦。  
- **数据与监控层**：负责数据的持久化、第三方数据接入以及系统的全方位监控。  
- **交互流程**：前端请求通过网关进入应用服务层；服务间的同步调用直接通过RPC/HTTP，异步任务则通过Kafka消息队列解耦；定时任务由调度中心统一触发。  
</callout>

### 2.3 核心业务流程

下图展示了从 **“用户通过OCR添加持仓”** 到 **“系统自动计算收益”**，再到 **“定时推送盈亏周报”** 的完整端到端流程，体现了各模块间的协同工作方式。

![preview](e2e_flow_diagram.mermaid)


### 2.4 技术选型

基于PRD明确的技术栈要求，结合后端开发的行业最佳实践，我们制定了以下技术选型方案：

<table header-row="true">  
<tr>  
<td>领域</td>  
<td>技术选型</td>  
<td>理由与说明</td>  
<td>替代方案</td>  
</tr>  
<tr>  
<td>**核心框架**</td>  
<td>**Java Spring Boot 3**</td>  
<td>PRD指定。生态成熟，社区活跃，开发效率高，与云原生技术栈（如容器化、微服务）兼容性好。</td>  
<td>Python (Django/FastAPI), Go (Gin)</td>  
</tr>  
<tr>  
<td>**数据库**</td>  
<td>**MySQL 8.x**</td>  
<td>PRD指定。最流行的开源关系型数据库，性能稳定，ACID特性满足金融数据一致性要求。</td>  
<td>PostgreSQL</td>  
</tr>  
<tr>  
<td>**数据库连接池**</td>  
<td>**HikariCP**</td>  
<td>Spring Boot 2.x 后默认连接池，性能极高，稳定可靠。</td>  
<td>Druid</td>  
</tr>  
<tr>  
<td>**ORM框架**</td>  
<td>**MyBatis-Plus**</td>  
<td>在MyBatis基础上提供强大增强功能，简化CRUD操作，提高开发效率，同时保留了SQL的灵活性。</td>  
<td>JPA/Hibernate</td>  
</tr>  
<tr>  
<td>**分布式缓存**</td>  
<td>**Redis**</td>  
<td>高性能内存数据库，用于缓存热点数据（如基金信息、用户信息、排行榜），降低数据库压力，提升接口响应速度。</td>  
<td>Memcached</td>  
</tr>  
<tr>  
<td>**消息队列**</td>  
<td>**Kafka**</td>  
<td>高吞吐量、持久化的分布式消息系统。用于异步解耦报表生成、通知推送、OCR处理等耗时任务，实现削峰填谷。</td>  
<td>RabbitMQ, RocketMQ</td>  
</tr>  
<tr>  
<td>**定时任务调度**</td>  
<td>**XXL-Job**</td>  
<td>分布式任务调度平台，提供可视化管理、任务编排、失败告警、分片广播等丰富功能，适用于定时拉取净值、生成报表等场景。</td>  
<td>Quartz (单体), Elastic-Job</td>  
</tr>  
<tr>  
<td>**API网关**</td>  
<td>**Nginx / Spring Cloud Gateway**</td>  
<td>Nginx负责反向代理和负载均衡。Spring Cloud Gateway提供更丰富的路由策略、过滤器和熔断等微服务治理能力。</td>  
<td>Kong, APISIX</td>  
</tr>  
<tr>  
<td>**对象存储**</td>  
<td>**阿里云OSS / MinIO**</td>  
<td>用于存储用户上传的OCR图片、生成的PDF/Excel报表文件等非结构化数据，提供高可用、高持久性的存储服务。</td>  
<td>AWS S3, 七牛云Kodo</td>  
</tr>  
<tr>  
<td>**日志与监控**</td>  
<td>**ELK Stack / Prometheus + Grafana**</td>  
<td>ELK (Elasticsearch, Logstash, Kibana) 用于集中式日志收集与检索。Prometheus + Grafana 用于指标监控与可视化报警。</td>  
<td>Loki, InfluxDB</td>  
</tr>  
<tr>  
<td>**链路追踪**</td>  
<td>**OpenTelemetry**</td>  
<td>CNCF标准，提供统一的API和SDK，用于生成、收集和导出追踪、指标和日志数据，实现分布式系统下的全链路追踪。</td>  
<td>SkyWalking, Zipkin</td>  
</tr>  
<tr>  
<td>**构建与部署**</td>  
<td>**Maven / Docker**</td>  
<td>Maven进行项目构建和依赖管理。Docker进行应用容器化，实现环境一致性与快速部署。</td>  
<td>Gradle / Podman</td>  
</tr>  
</table>

## 四、 模块化设计

系统将划分为多个高内聚、低耦合的模块，每个模块负责特定的业务领域。

### 4.1 用户与鉴权模块 (User & Auth Module)

- **职责边界**: 负责用户注册、登录、个人信息管理以及所有API接口的身份认证与权限控制。
- **内部流程**:
    1.  用户使用手机号/密码登录，服务校验凭证，成功后生成 **JWT Token** 返回给客户端。
    2.  客户端在后续请求的 `Authorization` Header 中携带此 Token。
    3.  API网关或全局拦截器（Filter）统一校验Token的有效性、是否过期，并解析出用户信息（如 `userId`）存入请求上下文，供后续业务逻辑使用。
- **扩展性设计**:
    - **认证方式**: 支持扩展第三方登录（微信、QQ等）。
    - **权限模型**: 未来可引入 **RBAC (Role-Based Access Control)** 模型，支持管理员、VIP用户等不同角色。

### 4.2 基金数据模块 (Fund Data Module)

- **职责边界**: 负责从所有第三方数据源接入、清洗、聚合和提供基金相关的静态与动态数据。是全系统的数据供给中枢。
- **内部流程**:
    1.  **定时拉取**: 通过 `XXL-Job` 配置定时任务，每日定时从天天基金、支付宝等公开API拉取全市场基金列表、历史净值、基金详情等数据。
    2.  **数据清洗与存储**: 对拉取的数据进行清洗、格式化，存储到 `Fund` 和 `MarketQuote` 表中。
    3.  **实时估值**: 定时任务在交易日内（如每5分钟）拉取基金的估算涨跌幅数据，更新到 `MarketQuote` 表的 `estimated_price` 字段，并推送到Redis缓存。
    4.  **数据服务**: 对内提供接口，供其他模块（如持仓、排行、预测）查询基金信息、最新净值、历史行情等。查询会优先命中Redis缓存，失败则回源数据库。
- **扩展性设计**:
    - **数据源适配器**: 设计 `DataSourceAdapter` 接口，每种数据源（天天基金、支付宝）实现为一个具体的适配器。未来新增数据源时，只需新增一个适配器实现，对上层业务无感。
    - **数据质量监控**: 建立数据核对机制，定期比对不同数据源的同一份数据，对差异过大的情况进行报警。

### 4.3 持仓管理模块 (Holding Management Module)

- **职责边界**: 负责用户所有持仓记录的增、删、改、查、导入、导出等全生命周期管理。
- **内部流程**:
    1.  **新增持仓**: 接收前端传入的持仓信息，校验数据合法性后存入 `Holding` 表。
    2.  **OCR识别流程**:
        a. 前端上传图片至对象存储（OSS），并将图片URL传给后端。
        b. 后端创建 `OCRJob` 记录，并通过Kafka发送一个OCR任务消息。
        c. OCR消费者服务接收消息，调用第三方OCR服务进行识别。
        d. 识别完成后，将结果更新回 `OCRJob` 表。前端通过轮询或WebSocket获取最终识别结果。
    3.  **批量导入**: 接收Excel文件，通过异步任务解析文件内容，逐条创建持仓记录，并将导入结果（成功、失败及原因）记录在 `ImportBatch` 表。
- **扩展性设计**:
    - **OCR服务策略化**: 设计 `OCRServiceProvider` 接口，可灵活切换不同的OCR供应商（如阿里云、腾讯云）。
    - **导入模板扩展**: Excel导入功能支持模板版本管理，未来可兼容不同格式的模板文件。

### 4.4 盈亏分析与报表模块 (P&L Analysis & Report Module)

- **职责边界**: 负责基于用户的持仓数据，进行复杂的盈亏计算、结构分析，并生成各类报表。
- **内部流程**:
    1.  **每日盈亏计算**: 定时任务每日收盘后触发，遍历所有用户的活跃持仓。对每一笔持仓，结合当日最新净值计算当日盈亏和累计盈亏，存入 `ProfitStat` 表。
    2.  **报表生成**: 定时任务（每周/每月）触发报表生成。
        a. 通过Kafka发送报表生成消息（包含用户ID、报告类型）。
        b. 报表消费者服务拉取该用户周期内的所有 `ProfitStat` 数据及持仓结构。
        c. 进行统计分析，渲染成HTML或Markdown格式的内容。
        d. 将生成的报表内容存入 `Report` 表，若需生成文件，则渲染为PDF后上传至OSS，并将URL存入 `file_url` 字段。
    3.  **实时分析查询**: 提供API接口，实时计算并返回用户的盈亏总览、持仓结构（饼图/柱状图所需数据）。
- **扩展性设计**:
    - **报表渲染管线**: 设计 `ReportPipeline`，将报表生成过程抽象为 "数据提取 -> 数据分析 -> 内容渲染 -> 持久化" 等多个可插拔的阶段。
    - **分析维度扩展**: 可方便地增加新的分析维度，如图表类型、风险分析模型等。

### 4.5 预测引擎模块 (Prediction Engine Module)

- **职责边界**: 提供基于历史数据的基金净值趋势预测能力，严格遵守合规要求。
- **内部流程**:
    1.  用户发起预测请求，传入基金代码和预测时长。
    2.  后端从 `MarketQuote` 表获取该基金的历史净值数据。
    3.  根据用户选择的算法（线性回归/历史均值），在内存中进行计算。
    4.  将计算出的未来趋势点位，连同风险提示文案，一同返回给前端进行绘制。
- **扩展性设计**:
    - **算法策略化**: 设计 `PredictionStrategy` 接口，每种预测算法（如线性回归、移动平均、ARIMA模型）都是一个具体实现。未来引入新算法时，只需增加新的策略类，对主流程无影响。

### 4.6 提醒通知模块 (Notification Module)

- **职责边界**: 负责向用户推送各类个性化消息，如净值更新、涨跌阈值提醒、报告生成通知。
- **内部流程**:
    1.  **触发**: 其他模块（如数据模块、报表模块）通过Kafka发送通知消息，消息体包含用户ID、通知类型和内容。
    2.  **消费与推送**: 通知消费者服务接收消息，根据用户设置判断是否需要推送。
    3.  **渠道分发**: 调用推送网关（如APNS, Firebase, 短信网关）将消息发送给用户。
    4.  **记录持久化**: 将发送的通知记录存入 `Notification` 表。
- **扩展性设计**:
    - **通知渠道抽象**: 设计 `NotificationChannel` 接口，支持多种推送渠道（App Push, 短信, 邮件, 微信模板消息等）的动态扩展。

## 五、 接口设计 (RESTful API)

所有接口均需通过身份认证（JWT Token），并在请求头中携带 `Authorization: Bearer <token>`。接口统一前缀为 `/api/v1`。

### 5.1 持仓管理 (Holdings)

#### 5.1.1 新增单笔持仓 `POST /holdings`
- **说明**: 手动添加一笔新的基金持仓记录。
- **请求Body**:
  ```json
  {
    "accountBookId": 1,
    "fundCode": "001186",
    "purchaseAmount": 10000.00,
    "purchasePrice": 1.2500,
    "shares": 8000.00,
    "purchaseDate": "2026-04-10",
    "platform": "支付宝",
    "categoryId": 5
  }
  ```
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "holdingId": 101
    }
  }
  ```
- **幂等性**: 非幂等。

#### 5.1.2 修改持仓信息 `PUT /holdings/{id}`
- **说明**: 更新指定ID的持仓记录。
- **请求Path**: `id` - 持仓记录ID
- **请求Body**:
  ```json
  {
    "purchaseAmount": 12000.00,
    "purchasePrice": 1.2300,
    "shares": 9756.10,
    "purchaseDate": "2026-04-12",
    "platform": "天天基金",
    "categoryId": 5
  }
  ```
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": true
  }
  ```
- **幂等性**: 幂等。

#### 5.1.3 删除持仓记录 `DELETE /holdings/{id}`
- **说明**: 删除指定ID的持仓记录（逻辑删除，状态置为 `deleted`）。
- **请求Path**: `id` - 持仓记录ID
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": true
  }
  ```
- **幂等性**: 幂等。

#### 5.1.4 查询持仓列表 `GET /holdings`
- **说明**: 分页查询指定账本下的持仓列表。
- **请求Query**:
  - `accountBookId` (long, 必填): 账本ID
  - `status` (string, 可选, 默认`active`): 状态, `active`|`redeemed`|`deleted`
  - `page` (int, 可选, 默认1): 页码
  - `size` (int, 可选, 默认20): 每页数量
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "page": 1,
      "size": 20,
      "total": 1,
      "list": [
        {
          "holdingId": 101,
          "fundCode": "001186",
          "fundName": "前海开源沪港深优势精选混合A",
          "shares": 9756.10,
          "currentPrice": 1.3500,
          "holdingValue": 13170.74,
          "dailyProfit": 131.71,
          "cumulativeProfit": 1170.74,
          "cumulativeReturnRate": "9.76%"
        }
      ]
    }
  }
  ```

#### 5.1.5 提交OCR识别任务 `POST /holdings/ocr-jobs`
- **说明**: 上传持仓截图，创建OCR识别任务。
- **请求Body**:
  ```json
  {
    "imageUrl": "https://your-oss-bucket/path/to/image.jpg"
  }
  ```
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "jobId": 201
    }
  }
  ```
- **幂等性**: 非幂等。

#### 5.1.6 查询OCR识别结果 `GET /holdings/ocr-jobs/{jobId}`
- **说明**: 轮询查询OCR任务的状态和识别结果。
- **请求Path**: `jobId` - OCR任务ID
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "jobId": 201,
      "status": "success", // pending, success, failed
      "result": [
        {
          "fundCode": "001186",
          "fundName": "前海开源沪港深优势精选混合A",
          "shares": 8000.00,
          "purchaseAmount": 10000.00,
          "confidence": 0.95 // 置信度
        }
      ]
    }
  }
  ```

### 5.2 基金查询 (Funds)

#### 5.2.1 搜索基金 `GET /funds/search`
- **说明**: 根据关键词搜索基金。
- **请求Query**:
  - `keyword` (string, 必填): 基金代码或名称关键词
  - `limit` (int, 可选, 默认10): 返回结果数量
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": [
      {
        "fundCode": "001186",
        "fundName": "前海开源沪港深优势精选混合A",
        "fundType": "混合型",
        "estimatedGrowthRate": "1.25%"
      }
    ]
  }
  ```

#### 5.2.2 获取基金详情 `GET /funds/{code}`
- **说明**: 获取指定基金的详细信息。
- **请求Path**: `code` - 基金代码
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "fundCode": "001186",
      "fundName": "前海开源沪港深优势精选混合A",
      "fundType": "混合型",
      "riskLevel": "中高风险",
      "fundCompany": "前海开源基金",
      "fundManager": "曲扬",
      "establishmentDate": "2015-05-05",
      "size": "50.18亿",
      "latestPrice": 1.3500,
      "priceDate": "2026-05-07",
      "estimatedPrice": 1.3669,
      "estimatedGrowthRate": "1.25%",
      "complianceNote": "估算值基于基金最新季报持仓推算，与实际净值可能存在偏差，仅供参考",
      "top10Holdings": [
        {
          "stockCode": "00700.HK",
          "stockName": "腾讯控股",
          "percentage": "9.80%"
        }
      ]
    }
  }
  ```

#### 5.2.3 获取基金历史净值 `GET /funds/{code}/history-prices`
- **说明**: 获取基金的历史净值曲线数据。
- **请求Path**: `code` - 基金代码
- **请求Query**:
  - `period` (string, 可选, 默认`1y`): 时间周期, `1w`|`1m`|`3m`|`6m`|`1y`|`all`
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": [
      {"date": "2026-05-06", "price": 1.3333},
      {"date": "2026-05-07", "price": 1.3500}
    ]
  }
  ```

#### 5.2.4 获取基金排行榜 `GET /funds/rankings`
- **说明**: 按不同维度获取基金排行。
- **请求Query**:
  - `type` (string, 可选, 默认`all`): 基金类型, `stock`|`hybrid`|`bond`|`currency`
  - `sortBy` (string, 可选, 默认`daily`): 排序字段, `daily`|`weekly`|`monthly`|`yearly`
  - `page` (int, 可选, 默认1): 页码
  - `size` (int, 可选, 默认20): 每页数量
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "page": 1,
      "size": 20,
      "total": 500,
      "list": [
        {
          "fundCode": "005827",
          "fundName": "易方达蓝筹精选混合",
          "latestPrice": 2.89,
          "growthRate": "3.21%"
        }
      ]
    }
  }
  ```

### 5.3 盈亏分析与报表 (P&L and Reports)

#### 5.3.1 获取盈亏总览 `GET /pnl/overview`
- **说明**: 获取指定账本的整体盈亏情况。
- **请求Query**:
  - `accountBookId` (long, 必填): 账本ID
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "totalAssets": 150000.00,
      "dailyProfit": 1500.00,
      "dailyReturnRate": "1.01%",
      "cumulativeProfit": 25000.00,
      "cumulativeReturnRate": "20.00%",
      "profitTrend": [
        {"date": "2026-05-06", "profit": 500.00},
        {"date": "2026-05-07", "profit": 1500.00}
      ]
    }
  }
  ```

#### 5.3.2 获取持仓结构分析 `GET /pnl/structure-analysis`
- **说明**: 获取持仓的结构分布数据，用于绘制图表。
- **请求Query**:
  - `accountBookId` (long, 必填): 账本ID
  - `dimension` (string, 必填): 分析维度, `type` (基金类型) | `platform` (平台) | `category` (自定义分类)
- **响应示例 (成功, dimension=type)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": [
      {"name": "股票型", "value": 80000.00, "percentage": "53.33%"},
      {"name": "混合型", "value": 50000.00, "percentage": "33.33%"},
      {"name": "债券型", "value": 20000.00, "percentage": "13.34%"}
    ]
  }
  ```

#### 5.3.3 查询盈亏报告列表 `GET /reports`
- **说明**: 分页查询生成的盈亏报告。
- **请求Query**:
  - `accountBookId` (long, 必填): 账本ID
  - `type` (string, 必填): 报告类型, `daily`|`weekly`|`monthly`
  - `page` (int, 可选, 默认1): 页码
  - `size` (int, 可选, 默认20): 每页数量
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "page": 1,
      "size": 20,
      "total": 4,
      "list": [
        {
          "reportId": 301,
          "title": "2026年第18周盈亏周报",
          "reportDate": "2026-05-05",
          "summary": "上周盈利5,800.00元，收益率3.5%。",
          "fileUrl": "https://your-oss-bucket/reports/weekly-301.pdf"
        }
      ]
    }
  }
  ```
  
### 5.4 收益预测 (Predictions)

#### 5.4.1 获取基金收益预测 `GET /predictions`
- **说明**: 对指定基金进行未来收益趋势预测。
- **请求Query**:
  - `fundCode` (string, 必填): 基金代码
  - `period` (string, 可选, 默认`7d`): 预测周期, `7d` | `30d`
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "fundCode": "001186",
      "historyPrices": [
        {"date": "2026-05-06", "price": 1.3333},
        {"date": "2026-05-07", "price": 1.3500}
      ],
      "predictions": {
        "linear": [
          {"date": "2026-05-08", "price": 1.3667},
          {"date": "2026-05-09", "price": 1.3834}
        ],
        "average": [
          {"date": "2026-05-08", "price": 1.3417},
          {"date": "2026-05-09", "price": 1.3417}
        ]
      },
      "riskWarning": "预测结果仅供参考，基于历史数据推算，不构成任何投资建议。"
    }
  }
  ```

### 5.5 智能提醒 (Notifications & Alerts)

#### 5.5.1 设置涨跌提醒 `POST /alerts`
- **说明**: 为指定基金设置涨跌幅提醒阈值。
- **请求Body**:
  ```json
  {
    "fundCode": "001186",
    "type": "rise", // rise | fall
    "threshold": 5.0 // 百分比, 如5.0代表5%
  }
  ```
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "alertId": 401
    }
  }
  ```

#### 5.5.2 查询提醒列表 `GET /notifications`
- **说明**: 分页获取用户的通知历史记录。
- **请求Query**:
  - `page` (int, 可选, 默认1): 页码
  - `size` (int, 可选, 默认20): 每页数量
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "page": 1,
      "size": 20,
      "total": 2,
      "list": [
        {
          "notificationId": 501,
          "type": "report",
          "title": "您的周报已生成",
          "content": "点击查看您上周的详细盈亏分析。",
          "isRead": false,
          "createdAt": "2026-05-05T09:00:00Z"
        }
      ]
    }
  }
  ```
  
### 5.6 账号与设置 (Account & Settings)

#### 5.6.1 获取用户信息 `GET /account/profile`
- **说明**: 获取当前登录用户的信息。
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "userId": 1,
      "username": "liduqiong",
      "avatar": "https://path/to/avatar.png",
      "phone": "188****8888"
    }
  }
  ```

#### 5.6.2 创建新账本 `POST /account/account-books`
- **说明**: 创建一个新的独立核算账本。
- **请求Body**: `{"name": "家庭持仓"}`
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "accountBookId": 2
    }
  }
  ```

#### 5.6.3 切换账本 `PUT /account/account-books/{id}/switch`
- **说明**: 将指定账本设置为当前默认账本。
- **请求Path**: `id` - 账本ID
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": true
  }
  ```

### 5.7 自选基金 (Watchlist)

#### 5.7.1 添加自选 `POST /watchlist`
- **说明**: 将一只基金添加到自选列表。
- **请求Body**: `{"fundCode": "005827"}`
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": {
      "watchlistId": 601
    }
  }
  ```

#### 5.7.2 获取自选列表 `GET /watchlist`
- **说明**: 获取用户的自选基金列表。
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": [
      {
        "fundCode": "005827",
        "fundName": "易方达蓝筹精选混合",
        "latestPrice": 2.89,
        "estimatedGrowthRate": "3.21%"
      }
    ]
  }
  ```

#### 5.7.3 移除自选 `DELETE /watchlist/{fundCode}`
- **说明**: 从自选列表中移除一只基金。
- **请求Path**: `fundCode` - 基金代码
- **响应示例 (成功)**:
  ```json
  {
    "code": 0,
    "message": "success",
    "data": true
  }
  ```

## 六、 稳定性与监控 (SRE)

为确保系统在千人并发量级下的稳定运行，并提供高质量的服务，需建立一套完善的SRE体系。

### 6.1 容量与性能预算

- **目标并发**: 核心交易链路（如查询、刷新）需支持 **1000 QPS**。
- **响应时间**:
  - **P99** 接口响应时间 < **500ms**（特别是数据查询类接口）。
  - **P95** 接口响应时间 < **200ms**。
- **资源预估**: 基于目标用户量（初期10万）和日活（10%），初步预估应用服务器需 **4核8G * 2台** 构成集群，数据库需 **8核16G** 配置，Redis需 **4G**以上内存。后续根据实际压力测试进行调整。

### 6.2 服务等级目标 (SLO/SLA)

- **核心API可用性 (SLO)**: **99.9%** (月度不可用时长 < 43.8分钟)。覆盖持仓、基金查询、盈亏分析等核心接口。
- **数据更新延迟 (SLO)**:
  - 基金净值更新延迟 < **30分钟**（T+1日净值）。
  - 盘中估值数据延迟 < **5分钟**。
- **报表生成及时率 (SLO)**: **99%** 的周报/月报能在规定时间（如周一9:00前）生成并推送。

### 6.3 可靠性设计

<table header-row="true">  
<tr>  
<td>**策略**</td>  
<td>**实现方案**</td>  
</tr>  
<tr>  
<td>**熔断与降级**</td>  
<td>引入 **Sentinel** 或 **Resilience4j** 组件。当依赖的第三方服务（如数据源API、OCR服务）出现故障或响应超时，主动进行熔断，阻止请求继续发往故障服务。对非核心功能（如市场热点、基金排行）进行降级处理，返回缓存数据或默认空值，保证核心功能可用。</td>  
</tr>  
<tr>  
<td>**重试机制**</td>  
<td>对外部调用（特别是网络请求），引入 **Spring Retry** 或手动实现重试逻辑。采用 **指数退避** 策略，避免在故障时瞬间加大对下游服务的压力。例如，拉取净值失败后，将在1s, 2s, 4s后重试。</td>  
</tr>  
<tr>  
<td>**限流保护**</td>  
<td>在API网关层（Nginx/Spring Cloud Gateway）配置基于 **令牌桶算法** 的全局限流策略，防止恶意流量冲击。在应用层，可对核心接口（如OCR提交、刷新）进行更精细的IP或用户ID级别限流。</td>  
</tr>  
<tr>  
<td>**幂等性保障**</td>  
<td>对所有写操作（POST/PUT/DELETE）设计幂等性。前端在首次请求时生成唯一 `Request-ID`，后端通过Redis记录已处理的 `Request-ID` 并设置过期时间，对重复请求直接返回成功，避免重复创建或修改数据。</td>  
</tr>  
<tr>  
<td>**死信队列**</td>  
<td>为Kafka中的关键Topic（如报表生成、通知推送）配置死信队列（DLQ）。当消息消费失败并达到最大重试次数后，自动将该消息投入DLQ。需有专门的监控和告警机制处理DLQ中的消息，便于人工介入排查问题。</td>  
</tr>  
<tr>  
<td>**灰度发布与回滚**</td>  
<td>采用 **蓝绿部署** 或 **金丝雀发布** 策略。通过Nginx或API网关进行流量切分，先将少量用户流量（如内部员工、白名单用户）导入新版本，观察稳定后再全量切换。每个版本发布需配备详细的回滚预案。</td>  
</tr>  
</table>

### 6.4 监控与报警

- **日志分级与审计**:
  - **日志框架**: 使用 **SLF4J + Logback**。
  - **分级**: 严格遵守日志级别规范：`DEBUG`用于开发调试；`INFO`记录关键业务流程节点（如用户登录、添加持仓）；`WARN`记录可预期的非关键错误（如第三方接口抖动）；`ERROR`记录严重影响功能的异常（如数据库连接失败、核心逻辑Panic）。
  - **审计**: 对所有敏感操作（如删除持仓、修改密码）记录详细的审计日志（`AuditLog`），包含操作人、时间、IP、操作内容。
  - **收集**: 通过 **Logstash** 或 **Filebeat** 将所有应用日志集中收集到 **Elasticsearch** 集群。

- **指标上报 (Metrics)**:
  - **框架**: 引入 **Micrometer** 与 **Spring Boot Actuator**，通过 `/actuator/prometheus` 端点暴露Prometheus格式的监控指标。
  - **核心指标**:
    - **系统指标**: JVM（堆内存、GC次数/耗时）、CPU使用率、线程池状态。
    - **接口指标**: QPS、响应时间（平均值、P99分位）、错误率。
    - **业务指标**: 每日新增用户数、持仓记录数、OCR任务成功率、消息队列堆积数。

- **报警策略**:
  - **工具**: 使用 **Prometheus Alertmanager** 配置报警规则。
  - **核心报警项**:
    - **服务可用性**: 核心API错误率在5分钟内持续高于 **1%**。
    - **服务性能**: 核心API的P99响应时间在5分钟内持续高于 **1秒**。
    - **数据同步**: 基金净值拉取任务连续 **3次** 失败。
    - **业务异常**: 预测任务/报表生成任务失败率在1小时内高于 **5%**。
    - **资源水位**: Kafka消息堆积量超过 **10,000** 条；数据库连接池使用率超过 **90%**。
    - **安全告警**: 短时间内同一IP请求次数超过限流阈值。

## 七、 安全设计

<grid cols="2">  
<column width="50">  
#### 7.1 认证与授权 (Authentication & Authorization)  
- **认证机制**: 采用 **JWT (JSON Web Token)**。用户登录成功后，服务器签发包含 `userId`、`roles`、`exp` (过期时间) 的Token。  
- **无状态会话**: 服务端不保存会话状态，每次请求都依赖Token进行校验，便于水平扩展。  
- **Token刷新**: 支持 **Refresh Token** 机制，在Access Token过期后，客户端可使用Refresh Token获取新的Access Token，提升用户体验。  
- **权限控制**: 基于 **Spring Security**，使用注解（如 `@PreAuthorize`）对接口进行精细化的权限控制。例如，删除操作需要特定权限。  
  
#### 7.2 数据安全  
- **传输加密**: 全站启用 **HTTPS**，确保数据在传输过程中不被窃听和篡改。  
- **存储加密**: 对数据库中的敏感字段（如用户手机号、密码）进行加密存储。密码必须使用 **BCrypt** 等加盐哈希算法。  
- **数据脱敏**: 在日志输出、接口返回和前端展示时，对手机号、身份证号等敏感信息进行脱敏处理（如 `188****8888`）。  
  
</column>  
<column width="50">  
#### 7.3 接口防护  
- **防刷机制**:  
  - **滑块验证码**: 在登录、注册等入口增加图形验证码，防止机器人爆破。  
  - **请求签名**: 对重要接口（如支付、下单，本项目暂无），可要求客户端对请求参数进行签名，防止参数被篡改。  
  - **令牌桶限流**: 结合前述限流策略，有效防止CC攻击。  
- **SQL注入防护**: 严禁拼接SQL。使用 **MyBatis-Plus** 等ORM框架，所有查询均通过参数化方式执行。  
- **XSS/CSRF防护**: Spring Security默认开启主流的Web安全防护。前端框架（Vue）也需配合进行XSS防护。  
  
#### 7.4 合规与操作安全  
- **操作确认**: 对删除持仓、清空自选等不可逆操作，前端必须进行二次弹窗确认。  
- **合规文案强制呈现**: 所有风险提示、免责声明等合规文案，不由前端写死，而是由后端接口（如 `/api/v1/compliance/texts`）统一提供。后端在返回预测结果、估值等数据时，强制带上对应的`riskWarning`字段，确保前端能够正确展示。  
</column>  
</grid>

## 八、 初始代码仓库规划

由于是新项目，一个良好开端至关重要。建议采用清晰的多模块（Multi-Module）Maven项目结构。

### 8.1 建议目录结构

```bash
fund-management-system/
├── pom.xml                   # 父POM，管理所有依赖版本
├── fund-app/                 # 启动模块 (Application)
│   ├── pom.xml
│   └── src/main/java/com/example/fund/
│       └── FundApplication.java
├── fund-domain/              # 领域模块 (Domain) - 实体、值对象、领域事件
│   ├── pom.xml
│   └── src/main/java/com/example/fund/domain/
│       ├── model/
│       └── event/
├── fund-application/         # 应用服务模块 (Application Service) - 业务逻辑编排
│   ├── pom.xml
│   └── src/main/java/com/example/fund/application/
│       ├── service/
│       └── impl/
├── fund-adapter/             # 适配器模块 (Adapter) - 对外接口、消息订阅、任务调度
│   ├── pom.xml
│   └── src/main/java/com/example/fund/adapter/
│       ├── web/ (RESTful Controllers)
│       ├── mq/ (Kafka Consumers)
│       └── job/ (XXL-Job Handlers)
└── fund-infrastructure/      # 基础设施模块 (Infrastructure) - DB、Redis、第三方服务客户端
    ├── pom.xml
    └── src/main/java/com/example/fund/infrastructure/
        ├── persistence/ (MyBatis Mappers, Repositories)
        ├── cache/ (Redis Utils)
        └── client/ (HTTP Clients)
```

### 8.2 后续演进路线

1.  **引入消息队列**: 在 `fund-infrastructure` 中添加Kafka客户端配置，在 `fund-adapter` 中创建消费者，处理来自 `fund-application` 发布的领域事件。
2.  **数据接入适配器**: 在 `fund-infrastructure` 中新增 `datasource` 包，实现 `DataSourceAdapter` 接口，用于对接天天基金、支付宝等。
3.  **拆分预测服务**: 当预测逻辑变得复杂或需要消耗大量计算资源时，可将 `PredictionEngine` 模块独立成一个微服务。届时，主应用通过RPC (如Dubbo/gRPC) 或HTTP调用该服务。
