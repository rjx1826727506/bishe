-- =============================================================
-- 周期任务 & 智能推荐 字段扩展
-- 执行日期：2026-05-04
-- =============================================================

-- 1. 给 biz_task 添加周期任务相关字段
-- recurring_type: 周期类型(0非周期 1每天 2每周 3每月 4自定义cron)
-- recurring_cron: cron表达式(仅recurring_type=4时使用)
-- recurring_parent_id: 周期父任务ID(由周期自动生成的子任务指向父任务)
-- recurring_enabled: 是否启用周期生成(0否1是)

ALTER TABLE biz_task ADD COLUMN recurring_type TINYINT(1) NOT NULL DEFAULT 0 COMMENT '周期类型(0非周期 1每天 2每周 3每月 4自定义cron)' AFTER checkin_type;
ALTER TABLE biz_task ADD COLUMN recurring_cron VARCHAR(100) DEFAULT NULL COMMENT 'cron表达式(仅recurring_type=4时使用)' AFTER recurring_type;
ALTER TABLE biz_task ADD COLUMN recurring_parent_id BIGINT(20) DEFAULT NULL COMMENT '周期父任务ID(子任务指向父)' AFTER recurring_cron;
ALTER TABLE biz_task ADD COLUMN recurring_enabled TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否启用周期生成(0否1是)' AFTER recurring_parent_id;
ALTER TABLE biz_task ADD COLUMN recurring_end_date DATE DEFAULT NULL COMMENT '周期任务结束日期(NULL=无限期)' AFTER recurring_enabled;

-- 2. 给 biz_task 添加索引（用于周期任务自动生成查询）
ALTER TABLE biz_task ADD INDEX idx_task_recurring (recurring_enabled, recurring_type);

-- 3. 插入周期任务自动生成的定时任务（每天凌晨1点执行）
-- 使用若依自带的 sys_job 表管理
INSERT INTO sys_job (job_name, job_group, invoke_target, cron_expression, misfire_policy, concurrent, status, create_by, create_time, remark)
VALUES ('周期任务自动生成', 'DEFAULT', 'recurringTaskJob.executeWithNoParams()', '0 0 1 * * ?', '3', '1', '0', 'admin', sysdate(), '每天凌晨1点扫描周期父任务，自动生成当天的子任务');

-- 4. 验证
DESC biz_task;
SELECT '周期任务字段+定时任务添加完成！' AS result;
