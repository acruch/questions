-- 小程序用户表
-- 启动时由 Spring SQL 初始化自动执行（CREATE TABLE IF NOT EXISTS，可重复执行）
CREATE TABLE IF NOT EXISTS `wx_user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `openid`        VARCHAR(64)  NOT NULL COMMENT '用户在当前小程序的唯一标识',
    `unionid`       VARCHAR(64)  DEFAULT NULL COMMENT '开放平台 unionid（绑定开放平台后才有）',
    `session_key`   VARCHAR(128) DEFAULT NULL COMMENT '微信会话密钥（敏感信息，生产环境应加密存储，且绝不能下发给小程序）',
    `nickname`      VARCHAR(64)  DEFAULT NULL COMMENT '昵称（用户通过昵称填写能力授权）',
    `avatar_url`    VARCHAR(512) DEFAULT NULL COMMENT '头像地址（生产环境应存自有对象存储的永久 URL）',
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
