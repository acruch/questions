-- ============================================================
-- 已有 MySQL 库从 v1（仅 wx_user）升级到 v2（问卷模块）手动脚本
-- 全新部署无需执行：schema.sql 已包含全部结构，且由应用启动自动执行。
-- ============================================================

-- 1) wx_user 增加角色列。
--    若该列已存在，本条会报 “Duplicate column name 'role'”，忽略即可。
ALTER TABLE `wx_user`
    ADD COLUMN `role` VARCHAR(16) NOT NULL DEFAULT 'USER'
        COMMENT '角色：USER 普通用户 / ADMIN 管理员' AFTER `avatar_url`;

-- 2) 问卷表
CREATE TABLE IF NOT EXISTS `questionnaire` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title`          VARCHAR(200)  NOT NULL COMMENT '问卷标题',
    `description`    VARCHAR(1000) DEFAULT NULL COMMENT '问卷说明',
    `status`         VARCHAR(16)   NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PUBLISHED/OFFLINE',
    `questions_json` LONGTEXT      COMMENT '题目定义 JSON 数组',
    `creator_id`     BIGINT        DEFAULT NULL COMMENT '创建人',
    `answer_count`   INT           NOT NULL DEFAULT 0 COMMENT '提交数',
    `published_at`   DATETIME      DEFAULT NULL,
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='问卷表';

-- 3) 提交记录表
CREATE TABLE IF NOT EXISTS `answer_record` (
    `id`               BIGINT      NOT NULL AUTO_INCREMENT,
    `questionnaire_id` BIGINT      NOT NULL,
    `user_id`          BIGINT      NOT NULL,
    `openid`           VARCHAR(64) DEFAULT NULL,
    `answers_json`     LONGTEXT,
    `cost_seconds`     INT         DEFAULT NULL,
    `created_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_q_user` (`questionnaire_id`, `user_id`),
    KEY `idx_questionnaire` (`questionnaire_id`),
    KEY `idx_user` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='问卷提交记录';

-- 4) 也可以直接把某个 openid 提升为管理员（或配置环境变量 WX_ADMIN_OPENIDS 后重新登录自动授权）：
-- UPDATE wx_user SET role = 'ADMIN' WHERE openid = '替换为管理员openid';
