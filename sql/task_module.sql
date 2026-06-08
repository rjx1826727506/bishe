-- --------------------------------------------------------
-- 任务管理（二次开发模块）SQL
-- 说明：
-- 1) 仅新增业务表与菜单权限，不修改若依原表结构
-- 2) 菜单ID使用 20000+ 段，尽量避免与已有数据冲突
-- --------------------------------------------------------

-- ----------------------------
-- 1、任务分类表
-- ----------------------------
drop table if exists biz_task_category;
create table biz_task_category (
  category_id        bigint(20)      not null auto_increment    comment '分类ID',
  category_name      varchar(64)     not null                   comment '分类名称',
  remark             varchar(500)    default ''                 comment '备注',
  user_id            bigint(20)      not null                   comment '所属用户ID',
  create_by          varchar(64)     default ''                 comment '创建者',
  create_time        datetime                                   comment '创建时间',
  update_by          varchar(64)     default ''                 comment '更新者',
  update_time        datetime                                   comment '更新时间',
  primary key (category_id)
) engine=innodb auto_increment=1 comment = '任务分类表';

-- ----------------------------
-- 2、任务表
-- ----------------------------
drop table if exists biz_task;
create table biz_task (
  task_id                bigint(20)      not null auto_increment    comment '任务ID',
  task_name              varchar(200)    not null                   comment '任务名称',
  task_content           text                                       comment '任务内容',
  start_time             datetime                                   comment '开始时间',
  end_time               datetime                                   comment '结束时间',
  status                 varchar(10)     not null default 'ToDo'    comment '任务状态(ToDo/Doing/Done)',
  user_id                bigint(20)      not null                   comment '所属用户ID',
  category_id            bigint(20)                                  comment '分类ID',
  remind_enabled         tinyint(1)      not null default 0         comment '是否启用提醒(0否1是)',
  remind_time            datetime                                   comment '提醒时间(目标时间点)',
  remind_advance_minutes int(11)         not null default 0         comment '提前提醒分钟数',
  remind_sent            tinyint(1)      not null default 0         comment '是否已产生提醒(0否1是)',
  create_by              varchar(64)     default ''                 comment '创建者',
  create_time            datetime                                   comment '创建时间',
  update_by              varchar(64)     default ''                 comment '更新者',
  update_time            datetime                                   comment '更新时间',
  primary key (task_id),
  key idx_task_user (user_id),
  key idx_task_status (status),
  key idx_task_category (category_id),
  key idx_task_name (task_name(100))
) engine=innodb auto_increment=1 comment = '任务表';


-- ========================================================
-- 菜单与权限（sys_menu / sys_role_menu）
-- 你可以把这段插入到现有库中（不影响原有菜单）
-- 注意：若库中尚未创建 sys_role_menu（通常由主库脚本 ry_20250522.sql 创建），
--       下面会使用 create table if not exists 进行一次兼容性创建。
-- ========================================================

-- 若角色-菜单表不存在则创建（与主库结构保持一致）
create table if not exists sys_role_menu (
  role_id   bigint(20) not null comment '角色ID',
  menu_id   bigint(20) not null comment '菜单ID',
  primary key(role_id, menu_id)
) engine=innodb comment = '角色和菜单关联表';

-- 一级目录：任务管理
insert into sys_menu values('20000', '任务管理', '0', '5', 'task', null, '', '', 1, 0, 'M', '0', '0', '', 'clipboard', 'admin', sysdate(), '', null, '任务管理目录');

-- 二级菜单：任务、分类、统计、AI、推荐
insert into sys_menu values('20010', '任务列表',   '20000', '1', 'task',      'task/task/index',      '', '', 1, 0, 'C', '0', '0', 'task:task:list',      'list', 'admin', sysdate(), '', null, '任务列表菜单');
insert into sys_menu values('20011', '日历视图',   '20000', '2', 'calendar',  'task/calendar/index',  '', '', 1, 0, 'C', '0', '0', 'task:task:list',      'date', 'admin', sysdate(), '', null, '任务日历菜单');
insert into sys_menu values('20012', '看板视图',   '20000', '3', 'kanban',    'task/kanban/index',    '', '', 1, 0, 'C', '0', '0', 'task:task:list',      'chart', 'admin', sysdate(), '', null, '任务看板菜单');
insert into sys_menu values('20020', '分类管理',   '20000', '4', 'category',  'task/category/index',  '', '', 1, 0, 'C', '0', '0', 'task:category:list',  'tree', 'admin', sysdate(), '', null, '任务分类菜单');
insert into sys_menu values('20030', '统计分析',   '20000', '5', 'stats',     'task/stats/index',     '', '', 1, 0, 'C', '0', '0', 'task:stats:view',     'monitor', 'admin', sysdate(), '', null, '任务统计菜单');
insert into sys_menu values('20040', 'AI生成任务', '20000', '6', 'ai',        'task/ai/index',        '', '', 1, 0, 'C', '0', '0', 'task:ai:generate',    'guide', 'admin', sysdate(), '', null, 'AI生成任务菜单');
insert into sys_menu values('20050', '智能推荐',   '20000', '7', 'recommend', 'task/recommend/index', '', '', 1, 0, 'C', '0', '0', 'task:recommend:list', 'star', 'admin', sysdate(), '', null, '智能推荐菜单');

-- 任务按钮权限
insert into sys_menu values('20060', '任务查询', '20010', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:task:query',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20061', '任务新增', '20010', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:task:add',     '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20062', '任务修改', '20010', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:task:edit',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20063', '任务删除', '20010', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:task:remove',  '#', 'admin', sysdate(), '', null, '');

-- 分类按钮权限
insert into sys_menu values('20070', '分类查询', '20020', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:category:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20071', '分类新增', '20020', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:category:add',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20072', '分类修改', '20020', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:category:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20073', '分类删除', '20020', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:category:remove', '#', 'admin', sysdate(), '', null, '');

-- 推荐/生成
insert into sys_menu values('20080', 'AI解析',     '20040', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:ai:parse',        '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20081', 'AI生成',     '20040', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:ai:generate',     '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20082', '推荐查询',   '20050', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:recommend:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20083', '周期生成',   '20050', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:recommend:gen',   '#', 'admin', sysdate(), '', null, '');

-- 角色与菜单（超级管理员 role_id=1 通常不需要绑定，但这里也补齐；普通角色 role_id=2 也补齐）
insert into sys_role_menu values ('1', '20000');
insert into sys_role_menu values ('1', '20010');
insert into sys_role_menu values ('1', '20011');
insert into sys_role_menu values ('1', '20012');
insert into sys_role_menu values ('1', '20020');
insert into sys_role_menu values ('1', '20030');
insert into sys_role_menu values ('1', '20040');
insert into sys_role_menu values ('1', '20050');
insert into sys_role_menu values ('1', '20060');
insert into sys_role_menu values ('1', '20061');
insert into sys_role_menu values ('1', '20062');
insert into sys_role_menu values ('1', '20063');
insert into sys_role_menu values ('1', '20070');
insert into sys_role_menu values ('1', '20071');
insert into sys_role_menu values ('1', '20072');
insert into sys_role_menu values ('1', '20073');
insert into sys_role_menu values ('1', '20080');
insert into sys_role_menu values ('1', '20081');
insert into sys_role_menu values ('1', '20082');
insert into sys_role_menu values ('1', '20083');

insert into sys_role_menu values ('2', '20000');
insert into sys_role_menu values ('2', '20010');
insert into sys_role_menu values ('2', '20011');
insert into sys_role_menu values ('2', '20012');
insert into sys_role_menu values ('2', '20020');
insert into sys_role_menu values ('2', '20030');
insert into sys_role_menu values ('2', '20040');
insert into sys_role_menu values ('2', '20050');
insert into sys_role_menu values ('2', '20060');
insert into sys_role_menu values ('2', '20061');
insert into sys_role_menu values ('2', '20062');
insert into sys_role_menu values ('2', '20063');
insert into sys_role_menu values ('2', '20070');
insert into sys_role_menu values ('2', '20071');
insert into sys_role_menu values ('2', '20072');
insert into sys_role_menu values ('2', '20073');
insert into sys_role_menu values ('2', '20080');
insert into sys_role_menu values ('2', '20081');
insert into sys_role_menu values ('2', '20082');
insert into sys_role_menu values ('2', '20083');

