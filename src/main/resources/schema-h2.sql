-- H2（MySQL 兼容模式）建表脚本，仅用于 h2 profile 演示。
-- 与 schema.sql 结构对应，去掉 H2 不支持的 ENGINE/CHARSET/内联 COMMENT 等子句。
CREATE TABLE IF NOT EXISTS wx_user (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    openid        VARCHAR(64)  NOT NULL UNIQUE,
    unionid       VARCHAR(64),
    session_key   VARCHAR(128),
    nickname      VARCHAR(64),
    avatar_url    VARCHAR(512),
    role          VARCHAR(16)  NOT NULL DEFAULT 'USER',
    last_login_at DATETIME,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_wx_user_unionid ON wx_user (unionid);

CREATE TABLE IF NOT EXISTS questionnaire (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(200)  NOT NULL,
    description    VARCHAR(1000),
    status         VARCHAR(16)   NOT NULL DEFAULT 'DRAFT',
    questions_json CLOB,
    creator_id     BIGINT,
    answer_count   INT           NOT NULL DEFAULT 0,
    published_at   DATETIME,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_questionnaire_status ON questionnaire (status);

CREATE TABLE IF NOT EXISTS answer_record (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    questionnaire_id BIGINT NOT NULL,
    user_id          BIGINT NOT NULL,
    openid           VARCHAR(64),
    answers_json     CLOB,
    cost_seconds     INT,
    created_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_q_user UNIQUE (questionnaire_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_answer_questionnaire ON answer_record (questionnaire_id);
CREATE INDEX IF NOT EXISTS idx_answer_user ON answer_record (user_id);
