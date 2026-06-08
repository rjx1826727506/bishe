-- ========================================
-- 修复 biz_task 表的提醒字段默认值问题
-- 执行日期：2026-04-26
-- ========================================

-- 1. 先更新已存在的NULL值数据为默认值0
UPDATE biz_task SET remind_enabled = 0 WHERE remind_enabled IS NULL;
UPDATE biz_task SET remind_sent = 0 WHERE remind_sent IS NULL;
UPDATE biz_task SET remind_advance_minutes = 0 WHERE remind_advance_minutes IS NULL;

-- 2. 修改表结构，设置默认值
ALTER TABLE biz_task 
MODIFY COLUMN remind_enabled TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否启用提醒(0否1是)',
MODIFY COLUMN remind_sent TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已产生提醒(0否1是)',
MODIFY COLUMN remind_advance_minutes INT(11) NOT NULL DEFAULT 0 COMMENT '提前提醒分钟数';

-- 3. 验证修改结果
DESC biz_task;
SELECT '修复完成！' AS result;
