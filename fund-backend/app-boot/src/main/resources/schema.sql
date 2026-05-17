-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(64)  NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    display_name VARCHAR(64),
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- 账本表
CREATE TABLE IF NOT EXISTS account_book (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    name       VARCHAR(128) NOT NULL,
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_account_book_user_name UNIQUE (user_id, name)
);
CREATE INDEX IF NOT EXISTS idx_account_book_user ON account_book (user_id);

-- 投资组合分类
CREATE TABLE IF NOT EXISTS portfolio_category (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT       NOT NULL,
    code    VARCHAR(64)  NOT NULL,
    name    VARCHAR(128) NOT NULL,
    CONSTRAINT uk_portfolio_category_user_code UNIQUE (user_id, code)
);

-- 持仓表
CREATE TABLE IF NOT EXISTS holding (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_book_id BIGINT        NOT NULL,
    fund_code       VARCHAR(32)   NOT NULL,
    fund_name       VARCHAR(128),
    purchase_amount DECIMAL(19,4),
    purchase_price  DECIMAL(19,4),
    shares          DECIMAL(19,4),
    purchase_date   DATE,
    platform        VARCHAR(64),
    category        VARCHAR(64),
    status          VARCHAR(16)   NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_holding_account_book ON holding (account_book_id);
CREATE INDEX IF NOT EXISTS idx_holding_fund_code ON holding (fund_code);

-- 基金基础信息
CREATE TABLE IF NOT EXISTS fund (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    code              VARCHAR(32)  NOT NULL UNIQUE,
    name              VARCHAR(128) NOT NULL,
    type              VARCHAR(32),
    company           VARCHAR(128),
    manager           VARCHAR(128),
    risk_level        VARCHAR(32),
    scale             DECIMAL(19,4),
    established_date  DATE
);

-- 基金行情/净值
CREATE TABLE IF NOT EXISTS market_quote (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    fund_code  VARCHAR(32)  NOT NULL,
    price_date DATE         NOT NULL,
    nav        DECIMAL(19,4),
    estimate   DECIMAL(19,4),
    growth_rate DECIMAL(10,4),
    CONSTRAINT uk_market_quote_code_date UNIQUE (fund_code, price_date)
);
CREATE INDEX IF NOT EXISTS idx_market_quote_code ON market_quote (fund_code);

-- 盈亏统计（按账本按日聚合）
CREATE TABLE IF NOT EXISTS profit_stat (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_book_id BIGINT        NOT NULL,
    stat_date       DATE          NOT NULL,
    total_assets    DECIMAL(19,4),
    daily_profit    DECIMAL(19,4),
    cumulative_profit DECIMAL(19,4),
    cumulative_return DECIMAL(10,4),
    CONSTRAINT uk_profit_stat_book_date UNIQUE (account_book_id, stat_date)
);
CREATE INDEX IF NOT EXISTS idx_profit_stat_book ON profit_stat (account_book_id);

-- 报告表（日/周/月）
CREATE TABLE IF NOT EXISTS report (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_book_id BIGINT       NOT NULL,
    type            VARCHAR(16)  NOT NULL,
    period_start    DATE         NOT NULL,
    period_end      DATE         NOT NULL,
    title           VARCHAR(256) NOT NULL,
    content         CLOB,
    file_url        VARCHAR(512),
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_report_book_type ON report (account_book_id, type);

-- 收益预测任务
CREATE TABLE IF NOT EXISTS prediction_task (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT       NOT NULL,
    fund_code     VARCHAR(32)  NOT NULL,
    method        VARCHAR(32)  NOT NULL,
    horizon_days  INT          NOT NULL,
    status        VARCHAR(16)  NOT NULL,
    result_json   CLOB,
    risk_warning  VARCHAR(512),
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    finished_at   TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_prediction_task_user ON prediction_task (user_id);

-- 通知设置
CREATE TABLE IF NOT EXISTS notification_setting (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id           BIGINT      NOT NULL UNIQUE,
    net_value_enabled BOOLEAN     NOT NULL,
    threshold_enabled BOOLEAN     NOT NULL,
    report_enabled    BOOLEAN     NOT NULL
);

-- 通知记录
CREATE TABLE IF NOT EXISTS notification (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    type       VARCHAR(32)  NOT NULL,
    title      VARCHAR(256) NOT NULL,
    content    VARCHAR(512),
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_notification_user ON notification (user_id);

-- OCR 任务
CREATE TABLE IF NOT EXISTS ocr_job (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    image_url  VARCHAR(512) NOT NULL,
    status     VARCHAR(16)  NOT NULL,
    result_json CLOB,
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- 批量导入任务
CREATE TABLE IF NOT EXISTS import_batch (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_book_id BIGINT        NOT NULL,
    total_count     INT           NOT NULL,
    success_count   INT           NOT NULL,
    failed_count    INT           NOT NULL,
    created_at      TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);

-- 审计日志
CREATE TABLE IF NOT EXISTS audit_log (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT,
    action     VARCHAR(64)  NOT NULL,
    resource   VARCHAR(128),
    detail     VARCHAR(1024),
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_audit_log_user ON audit_log (user_id);

-- 自选基金
CREATE TABLE IF NOT EXISTS watchlist (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT      NOT NULL,
    fund_code  VARCHAR(32) NOT NULL,
    created_at TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_watchlist_user_fund UNIQUE (user_id, fund_code)
);

-- 用户偏好
CREATE TABLE IF NOT EXISTS user_preference (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT       NOT NULL UNIQUE,
    default_account_book_id BIGINT,
    language            VARCHAR(16),
    theme               VARCHAR(16)
);

-- 用户反馈
CREATE TABLE IF NOT EXISTS feedback (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT,
    content     VARCHAR(1024) NOT NULL,
    image_url   VARCHAR(512),
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS feedback_image (
    feedback_id BIGINT       NOT NULL,
    image_url   VARCHAR(512) NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_feedback_image_feedback ON feedback_image (feedback_id);
