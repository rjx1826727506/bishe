-- 给 biz_task 表添加 checkin_type 字段
-- 打卡类型(0拍照 1定位 2全部)，null表示不启用打卡
ALTER TABLE biz_task ADD COLUMN checkin_type int(11) DEFAULT NULL COMMENT '打卡类型(0拍照1定位2全部)' AFTER remind_sent;
