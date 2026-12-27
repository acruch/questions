-- 小程序用户表
-- 启动时由 Spring SQL 初始化自动执行（CREATE TABLE IF NOT EXISTS，可重复执行）
CREATE TABLE IF NOT EXISTS `wx_user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `openid`        VARCHAR(64)  NOT NULL COMMENT '用户在当前小程序的唯一标识',
    `unionid`       VARCHAR(64)  DEFAULT NULL COMMENT '开放平台 unionid（绑定开放平台后才有）',
    `session_key`   VARCHAR(128) DEFAULT NULL COMMENT '微信会话密钥（敏感信息，生产环境应加密存储，且绝不能下发给小程序）',
    `nickname`      VARCHAR(64)  DEFAULT NULL COMMENT '昵称（用户通过昵称填写能力授权）',
    `avatar_url`    VARCHAR(512) DEFAULT NULL COMMENT '头像地址（生产环境应存自有对象存储的永久 URL）',
    `role`          VARCHAR(16)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER 普通用户 / ADMIN 管理员',
    `last_login_at` DATETIME     DEFAULT NULL COMMENT '最近一次登录时间',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`),
    KEY `idx_unionid` (`unionid`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT ='微信小程序用户表';

-- 问卷表：题目结构以 JSON 整体存储，适配单选/多选/填空/评分等题型
CREATE TABLE IF NOT EXISTS `questionnaire` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title`          VARCHAR(200)  NOT NULL COMMENT '问卷标题',
    `description`    VARCHAR(1000) DEFAULT NULL COMMENT '问卷说明',
    `status`         VARCHAR(16)   NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT 草稿 / PUBLISHED 已发布 / OFFLINE 已下架',
    `questions_json` LONGTEXT      COMMENT '题目定义 JSON 数组',
    `creator_id`     BIGINT        DEFAULT NULL COMMENT '创建人（wx_user.id）',
    `answer_count`   INT           NOT NULL DEFAULT 0 COMMENT '提交数冗余计数',
    `published_at`   DATETIME      DEFAULT NULL COMMENT '发布时间',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT ='问卷表';

-- 问卷提交记录：同一问卷 + 同一用户唯一，实现每人限答一次
CREATE TABLE IF NOT EXISTS `answer_record` (
    `id`               BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `questionnaire_id` BIGINT   NOT NULL COMMENT '问卷 ID',
    `user_id`          BIGINT   NOT NULL COMMENT '提交用户（wx_user.id）',
    `openid`           VARCHAR(64) DEFAULT NULL COMMENT '提交人 openid（冗余，便于排查）',
    `answers_json`     LONGTEXT COMMENT '答案 JSON 数组',
    `cost_seconds`     INT      DEFAULT NULL COMMENT '填写耗时（秒）',
    `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_q_user` (`questionnaire_id`, `user_id`),
    KEY `idx_questionnaire` (`questionnaire_id`),
    KEY `idx_user` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT ='问卷提交记录表';
