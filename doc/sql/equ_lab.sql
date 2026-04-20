-- ----------------------------
-- 1、实验室管理表
-- ----------------------------
drop table if exists equ_lab;
create table equ_lab (
  lab_id              bigint(20)      not null auto_increment    comment '实验室ID',
  lab_name            varchar(100)    not null                   comment '实验室名称',
  leader              varchar(64)     default ''                 comment '负责人',
  phone               varchar(11)     default ''                 comment '联系电话',
  email               varchar(128)    default ''                 comment '电子邮件',
  status              char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag            char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by           varchar(64)     default ''                 comment '创建者',
  create_time 	      datetime                                   comment '创建时间',
  update_by           varchar(64)     default ''                 comment '更新者',
  update_time         datetime                                   comment '更新时间',
  remark              varchar(500)    default null               comment '备注',
  primary key (lab_id)
) engine=innodb auto_increment=100 comment = '实验室管理表';

-- ----------------------------
-- 2、菜单权限初始化 (实验室管理作为一级菜单)
-- ----------------------------
-- 一级菜单：实验室管理
insert into sys_menu values('4000', '实验室管理', '0', '5', 'lab', 'equipment/lab/index', '', '', 1, 0, 'C', '0', '0', 'equipment:lab:list', 'education', 'admin', sysdate(), '', null, '实验室管理菜单');

-- 实验室管理按钮权限
insert into sys_menu values('4001', '实验室查询', '4000', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:lab:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('4002', '实验室新增', '4000', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:lab:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('4003', '实验室修改', '4000', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:lab:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('4004', '实验室删除', '4000', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:lab:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('4005', '实验室导出', '4000', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:lab:export', '#', 'admin', sysdate(), '', null, '');
