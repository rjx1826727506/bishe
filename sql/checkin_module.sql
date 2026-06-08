-- ----------------------------
-- 3、打卡记录表
-- ----------------------------
drop table if exists biz_checkin;
create table biz_checkin (
  checkin_id        bigint(20)      not null auto_increment    comment '打卡ID',
  task_id           bigint(20)      not null                   comment '关联任务ID',
  user_id           bigint(20)      not null                   comment '打卡用户ID',
  checkin_type      tinyint(2)      not null default 0         comment '打卡类型(0拍照1位置2全部)',
  photo_url         varchar(500)     default ''                 comment '拍照图片地址',
  latitude          varchar(50)      default ''                 comment '纬度',
  longitude         varchar(50)      default ''                 comment '经度',
  address           varchar(255)     default ''                 comment '打卡地址',
  remark            varchar(500)     default ''                 comment '打卡备注',
  checkin_time      datetime        not null                   comment '打卡时间',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (checkin_id),
  key idx_checkin_task (task_id),
  key idx_checkin_user (user_id)
) engine=innodb auto_increment=1 comment = '打卡记录表';

-- ----------------------------
-- 为任务表添加打卡类型字段
-- ----------------------------
ALTER TABLE biz_task ADD COLUMN checkin_type tinyint(2) NOT NULL DEFAULT 2 COMMENT '打卡类型(0拍照1位置2全部)' AFTER remind_sent;

-- 为打卡记录表添加任务名称冗余字段（方便查询）
ALTER TABLE biz_checkin ADD COLUMN task_name varchar(200) DEFAULT '' COMMENT '任务名称' AFTER task_id;

-- ----------------------------
-- 添加打卡相关菜单
-- ----------------------------
-- 移动端菜单
insert into sys_menu values('20100', '移动端', '20000', '8', 'mobile', 'mobile/entry/index', '', '', 1, 0, 'C', '0', '0', '', 'mobile', 'admin', sysdate(), '', null, '移动端入口');

-- 打卡记录菜单（后台管理）
insert into sys_menu values('20110', '打卡记录', '20000', '9', 'checkin', 'task/checkin/index', '', '', 1, 0, 'C', '0', '0', 'task:checkin:list', 'documentation', 'admin', sysdate(), '', null, '打卡记录菜单');
insert into sys_menu values('20111', '打卡查询', '20110', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:checkin:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('20112', '打卡删除', '20110', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'task:checkin:remove', '#', 'admin', sysdate(), '', null, '';

-- 角色与菜单绑定
insert into sys_role_menu values ('1', '20100');
insert into sys_role_menu values ('1', '20110');
insert into sys_role_menu values ('1', '20111');
insert into sys_role_menu values ('1', '20112');

insert into sys_role_menu values ('2', '20100');
insert into sys_role_menu values ('2', '20110');
insert into sys_role_menu values ('2', '20111');
insert into sys_role_menu values ('2', '20112');
