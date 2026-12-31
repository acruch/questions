-- ============================================================
-- MySQL 账号与权限初始化脚本（一次性执行，需用高权账号，如 root）
--
-- 库名：wx_login_demo
-- 兼容：MySQL 5.7 / 8.0（含微信云托管的 TDSQL-C / MySQL 实例）
--
-- 执行方式（任选其一）：
--   1) 命令行：mysql -h <host> -P <port> -u root -p --default-character-set=utf8mb4 < tools/mysql-init-account.sql
--   2) 云托管控制台 → 数据库 → SQL 执行窗口，整段粘贴执行
--
-- ⚠️ 执行前先把下面两处密码改掉，不要直接用在生产。
-- ============================================================

-- ------------------------------------------------------------
-- 1) 建库（已存在则跳过）
--    字符集必须是 utf8mb4：题目/答案里有中文与 emoji
-- ------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS `wx_login_demo`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 2) 运行时账号 wxapp：应用连库用，只给 DML，一条 DDL 都不给
--    对应：/api/auth/**、/api/surveys/**、/api/admin/** 的全部读写
--    注意：不给 CREATE，所以必须把 spring.sql.init.mode 设为 never，
--          表结构改由 wxmig 执行 schema.sql 建好
-- ------------------------------------------------------------
CREATE USER IF NOT EXISTS 'wxapp'@'%' IDENTIFIED BY 'ChangeMe_Runtime_2026!';
GRANT SELECT, INSERT, UPDATE, DELETE
    ON `wx_login_demo`.* TO 'wxapp'@'%';

-- ------------------------------------------------------------
-- 3) 迁移账号 wxmig：只在建表/改表时启用，平时可回收或直接删除
--    CREATE  ← schema.sql 里的 CREATE TABLE IF NOT EXISTS
--    ALTER   ← schema-mysql-upgrade-v2.sql 补 role 列
--    INDEX   ← 单独执行 CREATE INDEX 时（建表语句内的 KEY 只需 CREATE）
--    DROP    ← 需要重建表时；不需要就别给
-- ------------------------------------------------------------
CREATE USER IF NOT EXISTS 'wxmig'@'%' IDENTIFIED BY 'ChangeMe_Migrate_2026!';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, DROP
    ON `wx_login_demo`.* TO 'wxmig'@'%';

FLUSH PRIVILEGES;

-- ------------------------------------------------------------
-- 4) 核对结果
-- ------------------------------------------------------------
SHOW GRANTS FOR 'wxapp'@'%';
SHOW GRANTS FOR 'wxmig'@'%';

-- ------------------------------------------------------------
-- 5) 建表 / 升级（用 wxmig 执行，二选一）
--    全新库：执行 src/main/resources/schema.sql
--    旧库升级：执行 src/main/resources/schema-mysql-upgrade-v2.sql
--    执行完记得把应用配置里的建表关掉：
--      spring.sql.init.mode = never
-- ------------------------------------------------------------

-- ------------------------------------------------------------
-- 6) 回收权限 / 删账号（迁移完成后建议执行）
-- ------------------------------------------------------------
-- REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'wxmig'@'%';
-- DROP USER 'wxmig'@'%';

-- ------------------------------------------------------------
-- 7) 单独授权某个 openid 为管理员（与 WX_ADMIN_OPENIDS 二选一）
-- ------------------------------------------------------------
-- UPDATE `wx_login_demo`.`wx_user` SET `role` = 'ADMIN' WHERE `openid` = '替换为真实openid';

-- ============================================================
-- 权限对照表（为什么要这些）
--   SELECT       查用户、查问卷、查答卷、联表查记录标题
--   INSERT       新用户注册、新建问卷、提交答卷
--   UPDATE       登录时间、角色、问卷内容/状态、答卷计数
--   DELETE       目前业务未用到，留作后续删除问卷/作废答卷
--   CREATE       建表（schema.sql）
--   ALTER        加列（升级脚本）
--   INDEX        单独加索引
--   DROP         删表重建（可不给）
--   不需要的：GRANT OPTION / FILE / SUPER / CREATE USER / RELOAD / SHUTDOWN
-- ============================================================
