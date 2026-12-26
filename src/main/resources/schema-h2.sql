-- H2（MySQL 兼容模式）建表脚本，仅用于 h2 profile 演示。
-- 与 schema.sql 的 wx_user 结构对应，去掉 H2 不支持的 ENGINE/CHARSET/内联 COMMENT 等子句。
CREATE TABLE IF NOT EXISTS wx_user (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    openid        VARCHAR(64)  NOT NULL UNIQUE,
    unionid       VARCHAR(64),
    session_key   VARCHAR(128),
    nickname      VARCHAR(64),
    avatar_url    VARCHAR(512),
    last_login_at DATETIME,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_wx_user_unionid ON wx_user (unionid);
