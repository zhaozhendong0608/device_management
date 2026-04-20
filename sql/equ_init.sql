-- ----------------------------
-- 1、设备台账表
-- ----------------------------
drop table if exists equ_device;
create table equ_device (
  device_id           bigint(20)      not null auto_increment    comment '设备ID',
  device_name         varchar(100)    not null                   comment '设备名称',
  device_model        varchar(100)    default ''                 comment '设备型号',
  device_sn           varchar(100)    default ''                 comment '院内编号',
  factory_sn          varchar(100)    default ''                 comment '出厂编号',
  device_type         varchar(100)    default ''                 comment '设备分类',
  lab_id              bigint(20)      default null               comment '归属实验室(部门ID)',
  last_inspect_date   datetime        default null               comment '上次检定日期',
  inspect_cycle       int(4)          default 12                 comment '检定周期(月)',
  next_inspect_date   datetime        default null               comment '下次检定日期',
  status              char(1)         default '0'                comment '状态（0正常 1预警 2逾期 3维修 4报废）',
  del_flag            char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by           varchar(64)     default ''                 comment '创建者',
  create_time 	      datetime                                   comment '创建时间',
  update_by           varchar(64)     default ''                 comment '更新者',
  update_time         datetime                                   comment '更新时间',
  remark              varchar(500)    default null               comment '备注',
  primary key (device_id)
) engine=innodb auto_increment=100 comment = '设备台账表';

-- ----------------------------
-- 2、检定记录表
-- ----------------------------
drop table if exists equ_inspect_record;
create table equ_inspect_record (
  record_id           bigint(20)      not null auto_increment    comment '记录ID',
  device_id           bigint(20)      not null                   comment '设备ID',
  inspect_date        datetime        not null                   comment '检定日期',
  inspect_org         varchar(255)    default ''                 comment '检定单位',
  certificate_no      varchar(100)    default ''                 comment '证书编号',
  inspect_result      char(1)         default '0'                comment '检定结果（0合格 1不合格）',
  certificate_file    varchar(255)    default ''                 comment '证书文件路径',
  next_inspect_date   datetime        default null               comment '下次检定日期',
  create_by           varchar(64)     default ''                 comment '创建者',
  create_time 	      datetime                                   comment '创建时间',
  update_by           varchar(64)     default ''                 comment '更新者',
  update_time         datetime                                   comment '更新时间',
  remark              varchar(500)    default null               comment '备注',
  primary key (record_id)
) engine=innodb auto_increment=100 comment = '检定记录表';

-- ----------------------------
-- 3、菜单权限初始化
-- ----------------------------
-- 一级菜单：设备管理
insert into sys_menu values('3000', '设备管理', '0', '4', 'equipment', null, '', '', 1, 0, 'M', '0', '0', '', 'tool', 'admin', sysdate(), '', null, '设备管理目录');

-- 二级菜单：设备台账
insert into sys_menu values('3001', '设备台账', '3000', '1', 'device', 'equipment/device/index', '', '', 1, 0, 'C', '0', '0', 'equipment:device:list', 'table', 'admin', sysdate(), '', null, '设备台账菜单');
-- 设备台账按钮
insert into sys_menu values('3002', '设备查询', '3001', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:device:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3003', '设备新增', '3001', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:device:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3004', '设备修改', '3001', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:device:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3005', '设备删除', '3001', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:device:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3006', '设备导出', '3001', '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:device:export', '#', 'admin', sysdate(), '', null, '');

-- 二级菜单：检定记录
insert into sys_menu values('3007', '检定记录', '3000', '2', 'record', 'equipment/record/index', '', '', 1, 0, 'C', '0', '0', 'equipment:record:list', 'list', 'admin', sysdate(), '', null, '检定记录菜单');
-- 检定记录按钮
insert into sys_menu values('3008', '记录查询', '3007', '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:record:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3009', '记录新增', '3007', '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:record:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3010', '记录删除', '3007', '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:record:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('3011', '记录导出', '3007', '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'equipment:record:export', '#', 'admin', sysdate(), '', null, '');
