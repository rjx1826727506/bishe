-- =============================================================
-- 修复脚本：为已注册但无角色的用户补分配"普通角色"(role_id=2)
-- 以及确保普通角色拥有所有任务管理权限
-- =============================================================

-- 1) 确保普通角色(role_id=2)拥有任务管理菜单权限（如已存在会报主键冲突，可忽略）
-- 目录
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20000');
-- 菜单
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20010');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20011');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20012');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20020');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20030');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20040');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20050');
-- 按钮权限
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20060');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20061');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20062');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20063');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20070');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20071');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20072');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20073');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20080');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20081');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20082');
INSERT IGNORE INTO sys_role_menu VALUES ('2', '20083');

-- 2) 为已注册但无角色的用户补分配"普通角色"(role_id=2)
INSERT INTO sys_user_role (user_id, role_id)
SELECT u.user_id, 2
FROM sys_user u
LEFT JOIN sys_user_role ur ON u.user_id = ur.user_id
WHERE ur.role_id IS NULL
  AND u.del_flag = '0'
  AND u.user_id > 2;
