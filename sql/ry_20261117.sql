-- ----------------------------
-- 1、部门表
-- ----------------------------
drop table if exists sys_dept;
create table sys_dept (
                          id           bigint(20) NOT NULL COMMENT '部门id',
  parent_id         bigint(20)      default 0                  comment '父部门id',
                          ancestors    varchar(500) DEFAULT '' COMMENT '祖级列表',
  dept_name         varchar(30)     default ''                 comment '部门名称',
  order_num         int(4)          default 0                  comment '显示顺序',
  leader            varchar(20)     default null               comment '负责人',
  phone             varchar(11)     default null               comment '联系电话',
  email             varchar(50)     default null               comment '邮箱',
  status            char(1)         default '0'                comment '部门状态（0正常 1停用）',
                          deleted      tinyint(1)   DEFAULT 0 COMMENT '是否删除（0否 1是）',
                          created_by   varchar(64)  DEFAULT '' COMMENT '创建人',
                          created_time datetime COMMENT '创建时间',
                          updated_by   varchar(64)  DEFAULT '' COMMENT '更新人',
                          updated_time datetime COMMENT '更新时间',
                          PRIMARY KEY (id)
) ENGINE = innodb COMMENT = '部门表';

-- ----------------------------
-- 初始化-部门表数据
-- ----------------------------
INSERT INTO sys_dept
VALUES (100, 0, '0', '若依科技', 0, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);
INSERT INTO sys_dept
VALUES (101, 100, '0,100', '深圳总公司', 1, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);
INSERT INTO sys_dept
VALUES (102, 100, '0,100', '长沙分公司', 2, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);
INSERT INTO sys_dept
VALUES (103, 101, '0,100,101', '研发部门', 1, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);
INSERT INTO sys_dept
VALUES (104, 101, '0,100,101', '市场部门', 2, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);
INSERT INTO sys_dept
VALUES (105, 101, '0,100,101', '测试部门', 3, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);
INSERT INTO sys_dept
VALUES (106, 101, '0,100,101', '财务部门', 4, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);
INSERT INTO sys_dept
VALUES (107, 101, '0,100,101', '运维部门', 5, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);
INSERT INTO sys_dept
VALUES (108, 102, '0,100,102', '市场部门', 1, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);
INSERT INTO sys_dept
VALUES (109, 102, '0,100,102', '财务部门', 2, '若依', '15888888888', 'ry@qq.com', '0', 0, 'admin', SYSDATE(), '', NULL);


-- ----------------------------
-- 2、用户信息表
-- ----------------------------
drop table if exists sys_user;
create table sys_user (
  id                bigint(20)      NOT NULL                   COMMENT '用户ID',
  dept_id           bigint(20)      default null               comment '部门ID',
  user_name         varchar(30)     not null                   comment '用户账号',
  nick_name         varchar(30)     not null                   comment '用户昵称',
  email             varchar(50)     default ''                 comment '用户邮箱',
  phonenumber       varchar(11)     default ''                 comment '手机号码',
  sex               char(1)         default '0'                comment '用户性别（0男 1女 2未知）',
  avatar            varchar(100)    default ''                 comment '头像地址',
  password          varchar(100)    default ''                 comment '密码',
  status            char(1)         default '0'                comment '账号状态（0正常 1停用）',
  login_ip          varchar(128)    default ''                 comment '最后登录IP',
  login_date        datetime                                   comment '最后登录时间',
  pwd_update_date   datetime                                   comment '密码最后更新时间',
  deleted           tinyint(1)      default 0                  comment '是否删除（0否 1是）',
  created_by        varchar(64)     default ''                 comment '创建人',
  created_time      datetime                                   comment '创建时间',
  updated_by        varchar(64)     default ''                 comment '更新人',
  updated_time      datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (id)
) engine=innodb comment = '用户信息表';

-- ----------------------------
-- 初始化-用户信息表数据
-- ----------------------------
insert into sys_user (id, dept_id, user_name, nick_name, email, phonenumber, sex, avatar, password, status, login_ip, login_date, pwd_update_date, created_by, created_time, updated_by, updated_time, remark) values(1, 103, 'admin', '若依', 'ry@163.com', '15888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '管理员');
insert into sys_user (id, dept_id, user_name, nick_name, email, phonenumber, sex, avatar, password, status, login_ip, login_date, pwd_update_date, created_by, created_time, updated_by, updated_time, remark) values(2, 105, 'ry', '若依', 'ry@qq.com', '15666666666', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '127.0.0.1', sysdate(), sysdate(), 'admin', sysdate(), '', null, '测试员');


-- ----------------------------
-- 3、岗位信息表
-- ----------------------------
drop table if exists sys_post;
create table sys_post
(
  id            bigint(20)      NOT NULL                   COMMENT '岗位ID',
  post_code     varchar(64)     not null                   comment '岗位编码',
  post_name     varchar(50)     not null                   comment '岗位名称',
  post_sort     int(4)          not null                   comment '显示顺序',
  status        char(1)         default '0'                comment '状态（0正常 1停用）',
  deleted       tinyint(1)      default 0                  comment '是否删除（0否 1是）',
  created_by    varchar(64)     default ''                 comment '创建人',
  created_time  datetime                                   comment '创建时间',
  updated_by    varchar(64)     default ''                 comment '更新人',
  updated_time  datetime                                   comment '更新时间',
  remark        varchar(500)    default null               comment '备注',
  primary key (id)
) engine=innodb comment = '岗位信息表';

-- ----------------------------
-- 初始化-岗位信息表数据
-- ----------------------------
insert into sys_post (id, post_code, post_name, post_sort, status, created_by, created_time, updated_by, updated_time, remark) values(1, 'ceo',  '董事长',    1, '0', 'admin', sysdate(), '', null, '');
insert into sys_post (id, post_code, post_name, post_sort, status, created_by, created_time, updated_by, updated_time, remark) values(2, 'se',   '项目经理',  2, '0', 'admin', sysdate(), '', null, '');
insert into sys_post (id, post_code, post_name, post_sort, status, created_by, created_time, updated_by, updated_time, remark) values(3, 'hr',   '人力资源',  3, '0', 'admin', sysdate(), '', null, '');
insert into sys_post (id, post_code, post_name, post_sort, status, created_by, created_time, updated_by, updated_time, remark) values(4, 'user', '普通员工',  4, '0', 'admin', sysdate(), '', null, '');


-- ----------------------------
-- 4、角色信息表
-- ----------------------------
drop table if exists sys_role;
create table sys_role (
  id                   bigint(20)      NOT NULL                   COMMENT '角色ID',
  role_name            varchar(30)     not null                   comment '角色名称',
  role_key             varchar(100)    not null                   comment '角色权限字符串',
  role_sort            int(4)          not null                   comment '显示顺序',
  data_scope           char(1)         default '1'                comment '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限 5：仅本人数据权限）',
  menu_check_strictly  tinyint(1)      default 1                  comment '菜单树选择项是否关联显示',
  dept_check_strictly  tinyint(1)      default 1                  comment '部门树选择项是否关联显示',
  status               char(1)         DEFAULT '0'                COMMENT '角色状态（0正常 1停用）',
  deleted              tinyint(1)      DEFAULT 0                  COMMENT '是否删除（0否 1是）',
  created_by           varchar(64)     DEFAULT ''                 COMMENT '创建人',
  created_time         datetime                                   COMMENT '创建时间',
  updated_by           varchar(64)     DEFAULT ''                 COMMENT '更新人',
  updated_time         datetime                                   COMMENT '更新时间',
  remark               varchar(500)    default null               comment '备注',
  primary key (id)
) engine=innodb comment = '角色信息表';

-- ----------------------------
-- 初始化-角色信息表数据
-- ----------------------------
insert into sys_role (id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, created_by, created_time, updated_by, updated_time, remark) values(1, '超级管理员', 'admin',  1, '1', 1, 1, '0', 'admin', sysdate(), '', null, '超级管理员');
insert into sys_role (id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, created_by, created_time, updated_by, updated_time, remark) values(2, '普通角色',   'common', 2, '2', 1, 1, '0', 'admin', sysdate(), '', null, '普通角色');


-- ----------------------------
-- 5、菜单权限表
-- ----------------------------
drop table if exists sys_menu;
create table sys_menu (
                          id           bigint(20) NOT NULL COMMENT '菜单ID',
  menu_name         varchar(50)     not null                   comment '菜单名称',
  parent_id         bigint(20)      default 0                  comment '父菜单ID',
  order_num         int(4)          default 0                  comment '显示顺序',
  path              varchar(200)    default ''                 comment '路由地址',
  component         varchar(255)    default null               comment '组件路径',
                          `query`      varchar(255) DEFAULT NULL COMMENT '路由参数',
  route_name        varchar(50)     default ''                 comment '路由名称',
                          is_frame     char(1)      DEFAULT '1' COMMENT '是否为外链（0是 1否）',
                          is_cache     char(1)      DEFAULT '0' COMMENT '是否缓存（0缓存 1不缓存）',
  menu_type         char(1)         default ''                 comment '菜单类型（M目录 C菜单 F按钮）',
                          visible      char(1)      DEFAULT '0' COMMENT '显示状态（0显示 1隐藏）',
                          status       char(1)      DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  perms             varchar(100)    default null               comment '权限标识',
  icon              varchar(100)    default '#'                comment '菜单图标',
                          deleted      tinyint(1)   DEFAULT 0 COMMENT '是否删除（0否 1是）',
                          created_by   varchar(64)  DEFAULT '' COMMENT '创建人',
                          created_time datetime COMMENT '创建时间',
                          updated_by   varchar(64)  DEFAULT '' COMMENT '更新人',
                          updated_time datetime COMMENT '更新时间',
  remark            varchar(500)    default ''                 comment '备注',
                          PRIMARY KEY (id)
) ENGINE = innodb COMMENT = '菜单权限表';

-- ----------------------------
-- 初始化-菜单信息表数据
-- ----------------------------
-- 一级菜单
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1', '系统管理', '0', '1', 'system', NULL, '', '', 1, 0, 'M', '0', '0', '', 'system', 'admin', SYSDATE(), '', NULL, '系统管理目录');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('2', '系统监控', '0', '2', 'monitor', NULL, '', '', 1, 0, 'M', '0', '0', '', 'monitor', 'admin', SYSDATE(), '', NULL, '系统监控目录');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('3', '系统工具', '0', '3', 'tool', NULL, '', '', 1, 0, 'M', '0', '0', '', 'tool', 'admin', SYSDATE(), '', NULL, '系统工具目录');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('4', '若依官网', '0', '4', 'http://ruoyi.vip', NULL, '', '', 0, 0, 'M', '0', '0', '', 'guide', 'admin', SYSDATE(), '', NULL, '若依官网地址');
-- 二级菜单
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('100', '用户管理', '1', '1', 'user', 'system/user/index', '', '', 1, 0, 'C', '0', '0', 'system:user:list', 'user', 'admin', SYSDATE(), '', NULL, '用户管理菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('101', '角色管理', '1', '2', 'role', 'system/role/index', '', '', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples', 'admin', SYSDATE(), '', NULL, '角色管理菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('102', '菜单管理', '1', '3', 'menu', 'system/menu/index', '', '', 1, 0, 'C', '0', '0', 'system:menu:list', 'tree-table', 'admin', SYSDATE(), '', NULL, '菜单管理菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('103', '部门管理', '1', '4', 'dept', 'system/dept/index', '', '', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 'admin', SYSDATE(), '', NULL, '部门管理菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('104', '岗位管理', '1', '5', 'post', 'system/post/index', '', '', 1, 0, 'C', '0', '0', 'system:post:list', 'post', 'admin', SYSDATE(), '', NULL, '岗位管理菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('105', '字典管理', '1', '6', 'dict', 'system/dict/index', '', '', 1, 0, 'C', '0', '0', 'system:dict:list', 'dict', 'admin', SYSDATE(), '', NULL, '字典管理菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('106', '参数设置', '1', '7', 'config', 'system/config/index', '', '', 1, 0, 'C', '0', '0', 'system:config:list', 'edit', 'admin', SYSDATE(), '', NULL, '参数设置菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('107', '通知公告', '1', '8', 'notice', 'system/notice/index', '', '', 1, 0, 'C', '0', '0', 'system:notice:list', 'message', 'admin', SYSDATE(), '', NULL, '通知公告菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('108', '日志管理', '1', '9', 'log', '', '', '', 1, 0, 'M', '0', '0', '', 'log', 'admin', SYSDATE(), '', NULL, '日志管理菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('109', '在线用户', '2', '1', 'online', 'monitor/online/index', '', '', 1, 0, 'C', '0', '0', 'monitor:online:list', 'online', 'admin', SYSDATE(), '', NULL, '在线用户菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('110', '定时任务', '2', '2', 'job', 'monitor/job/index', '', '', 1, 0, 'C', '0', '0', 'monitor:job:list', 'job', 'admin', SYSDATE(), '', NULL, '定时任务菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('111', '数据监控', '2', '3', 'druid', 'monitor/druid/index', '', '', 1, 0, 'C', '0', '0', 'monitor:druid:list', 'druid', 'admin', SYSDATE(), '', NULL, '数据监控菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('112', '服务监控', '2', '4', 'server', 'monitor/server/index', '', '', 1, 0, 'C', '0', '0', 'monitor:server:list', 'server', 'admin', SYSDATE(), '', NULL, '服务监控菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('113', '缓存监控', '2', '5', 'cache', 'monitor/cache/index', '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis', 'admin', SYSDATE(), '', NULL, '缓存监控菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('114', '缓存列表', '2', '6', 'cacheList', 'monitor/cache/list', '', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis-list', 'admin', SYSDATE(), '', NULL, '缓存列表菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('115', '表单构建', '3', '1', 'build', 'tool/build/index', '', '', 1, 0, 'C', '0', '0', 'tool:build:list', 'build', 'admin', SYSDATE(), '', NULL, '表单构建菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('116', '代码生成', '3', '2', 'gen', 'tool/gen/index', '', '', 1, 0, 'C', '0', '0', 'tool:gen:list', 'code', 'admin', SYSDATE(), '', NULL, '代码生成菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('117', '系统接口', '3', '3', 'swagger', 'tool/swagger/index', '', '', 1, 0, 'C', '0', '0', 'tool:swagger:list', 'swagger', 'admin', SYSDATE(), '', NULL, '系统接口菜单');
-- 三级菜单
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('500', '操作日志', '108', '1', 'operlog', 'monitor/operlog/index', '', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list', 'form', 'admin', SYSDATE(), '', NULL, '操作日志菜单');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('501', '登录日志', '108', '2', 'logininfor', 'monitor/logininfor/index', '', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor', 'admin', SYSDATE(), '', NULL, '登录日志菜单');
-- 用户管理按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1000', '用户查询', '100', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1001', '用户新增', '100', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:add', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1002', '用户修改', '100', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1003', '用户删除', '100', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1004', '用户导出', '100', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:export', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1005', '用户导入', '100', '6', '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:import', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1006', '重置密码', '100', '7', '', '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd', '#', 'admin', SYSDATE(), '', NULL, '');
-- 角色管理按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1007', '角色查询', '101', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1008', '角色新增', '101', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:add', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1009', '角色修改', '101', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1010', '角色删除', '101', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1011', '角色导出', '101', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'system:role:export', '#', 'admin', SYSDATE(), '', NULL, '');
-- 菜单管理按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1012', '菜单查询', '102', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1013', '菜单新增', '102', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1014', '菜单修改', '102', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1015', '菜单删除', '102', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove', '#', 'admin', SYSDATE(), '', NULL, '');
-- 部门管理按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1016', '部门查询', '103', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1017', '部门新增', '103', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1018', '部门修改', '103', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1019', '部门删除', '103', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove', '#', 'admin', SYSDATE(), '', NULL, '');
-- 岗位管理按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1020', '岗位查询', '104', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1021', '岗位新增', '104', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:add', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1022', '岗位修改', '104', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1023', '岗位删除', '104', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:remove', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1024', '岗位导出', '104', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'system:post:export', '#', 'admin', SYSDATE(), '', NULL, '');
-- 字典管理按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1025', '字典查询', '105', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1026', '字典新增', '105', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:add', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1027', '字典修改', '105', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1028', '字典删除', '105', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1029', '字典导出', '105', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:dict:export', '#', 'admin', SYSDATE(), '', NULL, '');
-- 参数设置按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1030', '参数查询', '106', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1031', '参数新增', '106', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:add', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1032', '参数修改', '106', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1033', '参数删除', '106', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:remove', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1034', '参数导出', '106', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:config:export', '#', 'admin', SYSDATE(), '', NULL, '');
-- 通知公告按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1035', '公告查询', '107', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1036', '公告新增', '107', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:add', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1037', '公告修改', '107', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1038', '公告删除', '107', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'system:notice:remove', '#', 'admin', SYSDATE(), '', NULL, '');
-- 操作日志按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1039', '操作查询', '500', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1040', '操作删除', '500', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1041', '日志导出', '500', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export', '#', 'admin', SYSDATE(), '', NULL, '');
-- 登录日志按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1042', '登录查询', '501', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1043', '登录删除', '501', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1044', '日志导出', '501', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1045', '账户解锁', '501', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock', '#', 'admin', SYSDATE(), '', NULL, '');
-- 在线用户按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1046', '在线查询', '109', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1047', '批量强退', '109', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1048', '单条强退', '109', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 'admin', SYSDATE(), '', NULL, '');
-- 定时任务按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1049', '任务查询', '110', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1050', '任务新增', '110', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:add', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1051', '任务修改', '110', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1052', '任务删除', '110', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:remove', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1053', '状态修改', '110', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:changeStatus', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1054', '任务导出', '110', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'monitor:job:export', '#', 'admin', SYSDATE(), '', NULL, '');
-- 代码生成按钮
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1055', '生成查询', '116', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1056', '生成修改', '116', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1057', '生成删除', '116', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1058', '导入代码', '116', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1059', '预览代码', '116', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview', '#', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, `query`, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, created_by, created_time, updated_by, updated_time, remark)
VALUES ('1060', '生成代码', '116', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code', '#', 'admin', SYSDATE(), '', NULL, '');


-- ----------------------------
-- 6、用户和角色关联表  用户N-1角色
-- ----------------------------
drop table if exists sys_user_role;
create table sys_user_role (
  user_id   bigint(20) not null comment '用户ID',
  role_id   bigint(20) not null comment '角色ID',
  primary key(user_id, role_id)
) engine=innodb comment = '用户和角色关联表';

-- ----------------------------
-- 初始化-用户和角色关联表数据
-- ----------------------------
insert into sys_user_role values ('1', '1');
insert into sys_user_role values ('2', '2');


-- ----------------------------
-- 7、角色和菜单关联表  角色1-N菜单
-- ----------------------------
drop table if exists sys_role_menu;
create table sys_role_menu (
  role_id   bigint(20) not null comment '角色ID',
  menu_id   bigint(20) not null comment '菜单ID',
  primary key(role_id, menu_id)
) engine=innodb comment = '角色和菜单关联表';

-- ----------------------------
-- 初始化-角色和菜单关联表数据
-- ----------------------------
insert into sys_role_menu values ('2', '1');
insert into sys_role_menu values ('2', '2');
insert into sys_role_menu values ('2', '3');
insert into sys_role_menu values ('2', '4');
insert into sys_role_menu values ('2', '100');
insert into sys_role_menu values ('2', '101');
insert into sys_role_menu values ('2', '102');
insert into sys_role_menu values ('2', '103');
insert into sys_role_menu values ('2', '104');
insert into sys_role_menu values ('2', '105');
insert into sys_role_menu values ('2', '106');
insert into sys_role_menu values ('2', '107');
insert into sys_role_menu values ('2', '108');
insert into sys_role_menu values ('2', '109');
insert into sys_role_menu values ('2', '110');
insert into sys_role_menu values ('2', '111');
insert into sys_role_menu values ('2', '112');
insert into sys_role_menu values ('2', '113');
insert into sys_role_menu values ('2', '114');
insert into sys_role_menu values ('2', '115');
insert into sys_role_menu values ('2', '116');
insert into sys_role_menu values ('2', '117');
insert into sys_role_menu values ('2', '500');
insert into sys_role_menu values ('2', '501');
insert into sys_role_menu values ('2', '1000');
insert into sys_role_menu values ('2', '1001');
insert into sys_role_menu values ('2', '1002');
insert into sys_role_menu values ('2', '1003');
insert into sys_role_menu values ('2', '1004');
insert into sys_role_menu values ('2', '1005');
insert into sys_role_menu values ('2', '1006');
insert into sys_role_menu values ('2', '1007');
insert into sys_role_menu values ('2', '1008');
insert into sys_role_menu values ('2', '1009');
insert into sys_role_menu values ('2', '1010');
insert into sys_role_menu values ('2', '1011');
insert into sys_role_menu values ('2', '1012');
insert into sys_role_menu values ('2', '1013');
insert into sys_role_menu values ('2', '1014');
insert into sys_role_menu values ('2', '1015');
insert into sys_role_menu values ('2', '1016');
insert into sys_role_menu values ('2', '1017');
insert into sys_role_menu values ('2', '1018');
insert into sys_role_menu values ('2', '1019');
insert into sys_role_menu values ('2', '1020');
insert into sys_role_menu values ('2', '1021');
insert into sys_role_menu values ('2', '1022');
insert into sys_role_menu values ('2', '1023');
insert into sys_role_menu values ('2', '1024');
insert into sys_role_menu values ('2', '1025');
insert into sys_role_menu values ('2', '1026');
insert into sys_role_menu values ('2', '1027');
insert into sys_role_menu values ('2', '1028');
insert into sys_role_menu values ('2', '1029');
insert into sys_role_menu values ('2', '1030');
insert into sys_role_menu values ('2', '1031');
insert into sys_role_menu values ('2', '1032');
insert into sys_role_menu values ('2', '1033');
insert into sys_role_menu values ('2', '1034');
insert into sys_role_menu values ('2', '1035');
insert into sys_role_menu values ('2', '1036');
insert into sys_role_menu values ('2', '1037');
insert into sys_role_menu values ('2', '1038');
insert into sys_role_menu values ('2', '1039');
insert into sys_role_menu values ('2', '1040');
insert into sys_role_menu values ('2', '1041');
insert into sys_role_menu values ('2', '1042');
insert into sys_role_menu values ('2', '1043');
insert into sys_role_menu values ('2', '1044');
insert into sys_role_menu values ('2', '1045');
insert into sys_role_menu values ('2', '1046');
insert into sys_role_menu values ('2', '1047');
insert into sys_role_menu values ('2', '1048');
insert into sys_role_menu values ('2', '1049');
insert into sys_role_menu values ('2', '1050');
insert into sys_role_menu values ('2', '1051');
insert into sys_role_menu values ('2', '1052');
insert into sys_role_menu values ('2', '1053');
insert into sys_role_menu values ('2', '1054');
insert into sys_role_menu values ('2', '1055');
insert into sys_role_menu values ('2', '1056');
insert into sys_role_menu values ('2', '1057');
insert into sys_role_menu values ('2', '1058');
insert into sys_role_menu values ('2', '1059');
insert into sys_role_menu values ('2', '1060');

-- ----------------------------
-- 8、角色和部门关联表  角色1-N部门
-- ----------------------------
drop table if exists sys_role_dept;
create table sys_role_dept (
  role_id   bigint(20) not null comment '角色ID',
  dept_id   bigint(20) not null comment '部门ID',
  primary key(role_id, dept_id)
) engine=innodb comment = '角色和部门关联表';

-- ----------------------------
-- 初始化-角色和部门关联表数据
-- ----------------------------
insert into sys_role_dept values ('2', '100');
insert into sys_role_dept values ('2', '101');
insert into sys_role_dept values ('2', '105');


-- ----------------------------
-- 9、用户与岗位关联表  用户1-N岗位
-- ----------------------------
drop table if exists sys_user_post;
create table sys_user_post
(
  user_id   bigint(20) not null comment '用户ID',
  post_id   bigint(20) not null comment '岗位ID',
  primary key (user_id, post_id)
) engine=innodb comment = '用户与岗位关联表';

-- ----------------------------
-- 初始化-用户与岗位关联表数据
-- ----------------------------
insert into sys_user_post values ('1', '1');
insert into sys_user_post values ('2', '2');


-- ----------------------------
-- 10、操作日志记录
-- ----------------------------
drop table if exists sys_oper_log;
create table sys_oper_log (
  id                bigint(20)      NOT NULL                   COMMENT '日志主键',
  title             varchar(50)     default ''                 comment '模块标题',
  business_type     int(2)          default 0                  comment '业务类型（0其它 1新增 2修改 3删除）',
  method            varchar(200)    default ''                 comment '方法名称',
  request_method    varchar(10)     default ''                 comment '请求方式',
  operator_type     int(1)          default 0                  comment '操作类别（0其它 1后台用户 2手机端用户）',
  oper_name         varchar(50)     default ''                 comment '操作人员',
  dept_name         varchar(50)     default ''                 comment '部门名称',
  oper_url          varchar(255)    default ''                 comment '请求URL',
  oper_ip           varchar(128)    default ''                 comment '主机地址',
  oper_location     varchar(255)    default ''                 comment '操作地点',
  oper_param        varchar(2000)   default ''                 comment '请求参数',
  json_result       varchar(2000)   default ''                 comment '返回参数',
  status            int(1)          default 0                  comment '操作状态（0正常 1异常）',
  error_msg         varchar(2000)   default ''                 comment '错误消息',
  oper_time         datetime                                   comment '操作时间',
  cost_time         bigint(20)      default 0                  comment '消耗时间',
  PRIMARY KEY (id),
  key idx_sys_oper_log_bt (business_type),
  key idx_sys_oper_log_s  (status),
  key idx_sys_oper_log_ot (oper_time)
) engine=innodb comment = '操作日志记录';


-- ----------------------------
-- 11、字典表（合并原字典类型表与字典数据表，parent_id=0为类型节点，子节点为字典数据）
-- ----------------------------
DROP TABLE IF EXISTS sys_dict;
CREATE TABLE sys_dict
(
    id           bigint(20) NOT NULL COMMENT '字典ID',
    parent_id    bigint(20)   DEFAULT 0 COMMENT '父字典ID（0为字典类型节点）',
    dict_name    varchar(100) DEFAULT '' COMMENT '字典名称（类型节点）',
  dict_type        varchar(100)    default ''                 comment '字典类型',
    dict_label   varchar(100) DEFAULT '' COMMENT '字典标签（数据节点）',
    dict_value   varchar(100) DEFAULT '' COMMENT '字典键值（数据节点，类型节点为空串）',
  dict_sort        int(4)          default 0                  comment '字典排序',
  css_class        varchar(100)    default null               comment '样式属性（其他样式扩展）',
  list_class       varchar(100)    default null               comment '表格回显样式',
  is_default       char(1)         default 'N'                comment '是否默认（Y是 N否）',
  status           char(1)         default '0'                comment '状态（0正常 1停用）',
  remark           varchar(500)    default null               comment '备注',
    deleted      tinyint(1)   DEFAULT 0 COMMENT '是否删除（0否 1是）',
    created_by   varchar(64)  DEFAULT '' COMMENT '创建人',
    created_time datetime COMMENT '创建时间',
    updated_by   varchar(64)  DEFAULT '' COMMENT '更新人',
    updated_time datetime COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dict_type_value (dict_type, dict_value),
    KEY idx_sys_dict_parent_id (parent_id)
) ENGINE = innodb COMMENT = '字典表';

-- 初始化-字典类型节点
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (1, 0, '用户性别', 'sys_user_sex', '', '0', '用户性别列表', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (2, 0, '菜单状态', 'sys_show_hide', '', '0', '菜单状态列表', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (3, 0, '系统开关', 'sys_normal_disable', '', '0', '系统开关列表', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (4, 0, '任务状态', 'sys_job_status', '', '0', '任务状态列表', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (5, 0, '任务分组', 'sys_job_group', '', '0', '任务分组列表', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (6, 0, '系统是否', 'sys_yes_no', '', '0', '系统是否列表', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (7, 0, '通知类型', 'sys_notice_type', '', '0', '通知类型列表', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (8, 0, '通知状态', 'sys_notice_status', '', '0', '通知状态列表', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (9, 0, '操作类型', 'sys_oper_type', '', '0', '操作类型列表', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_name, dict_type, dict_value, status, remark, created_by, created_time)
VALUES (10, 0, '系统状态', 'sys_common_status', '', '0', '登录状态列表', 'admin', SYSDATE());

-- 初始化-字典数据节点
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (100, 1, 'sys_user_sex', '男', '0', 1, '', '', 'Y', '0', '性别男', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (101, 1, 'sys_user_sex', '女', '1', 2, '', '', 'N', '0', '性别女', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (102, 1, 'sys_user_sex', '未知', '2', 3, '', '', 'N', '0', '性别未知', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (103, 2, 'sys_show_hide', '显示', '0', 1, '', 'primary', 'Y', '0', '显示菜单', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (104, 2, 'sys_show_hide', '隐藏', '1', 2, '', 'danger', 'N', '0', '隐藏菜单', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (105, 3, 'sys_normal_disable', '正常', '0', 1, '', 'primary', 'Y', '0', '正常状态', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (106, 3, 'sys_normal_disable', '停用', '1', 2, '', 'danger', 'N', '0', '停用状态', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (107, 4, 'sys_job_status', '正常', '0', 1, '', 'primary', 'Y', '0', '正常状态', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (108, 4, 'sys_job_status', '暂停', '1', 2, '', 'danger', 'N', '0', '停用状态', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (109, 5, 'sys_job_group', '默认', 'DEFAULT', 1, '', '', 'Y', '0', '默认分组', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (110, 5, 'sys_job_group', '系统', 'SYSTEM', 2, '', '', 'N', '0', '系统分组', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (111, 6, 'sys_yes_no', '是', 'Y', 1, '', 'primary', 'Y', '0', '系统默认是', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (112, 6, 'sys_yes_no', '否', 'N', 2, '', 'danger', 'N', '0', '系统默认否', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (113, 7, 'sys_notice_type', '通知', '1', 1, '', 'warning', 'Y', '0', '通知', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (114, 7, 'sys_notice_type', '公告', '2', 2, '', 'success', 'N', '0', '公告', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (115, 8, 'sys_notice_status', '正常', '0', 1, '', 'primary', 'Y', '0', '正常状态', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (116, 8, 'sys_notice_status', '关闭', '1', 2, '', 'danger', 'N', '0', '关闭状态', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (117, 9, 'sys_oper_type', '其他', '0', 99, '', 'info', 'N', '0', '其他操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (118, 9, 'sys_oper_type', '新增', '1', 1, '', 'info', 'N', '0', '新增操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (119, 9, 'sys_oper_type', '修改', '2', 2, '', 'info', 'N', '0', '修改操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (120, 9, 'sys_oper_type', '删除', '3', 3, '', 'danger', 'N', '0', '删除操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (121, 9, 'sys_oper_type', '授权', '4', 4, '', 'primary', 'N', '0', '授权操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (122, 9, 'sys_oper_type', '导出', '5', 5, '', 'warning', 'N', '0', '导出操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (123, 9, 'sys_oper_type', '导入', '6', 6, '', 'warning', 'N', '0', '导入操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (124, 9, 'sys_oper_type', '强退', '7', 7, '', 'danger', 'N', '0', '强退操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (125, 9, 'sys_oper_type', '生成代码', '8', 8, '', 'warning', 'N', '0', '生成操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (126, 9, 'sys_oper_type', '清空数据', '9', 9, '', 'danger', 'N', '0', '清空操作', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (127, 10, 'sys_common_status', '成功', '0', 1, '', 'primary', 'N', '0', '正常状态', 'admin', SYSDATE());
INSERT INTO sys_dict (id, parent_id, dict_type, dict_label, dict_value, dict_sort, css_class, list_class, is_default, status, remark, created_by, created_time)
VALUES (128, 10, 'sys_common_status', '失败', '1', 2, '', 'danger', 'N', '0', '停用状态', 'admin', SYSDATE());


-- ----------------------------
-- 13、参数配置表
-- ----------------------------
drop table if exists sys_config;
create table sys_config (
                            id           bigint(20) NOT NULL COMMENT '参数主键',
  config_name       varchar(100)    default ''                 comment '参数名称',
  config_key        varchar(100)    default ''                 comment '参数键名',
  config_value      varchar(500)    default ''                 comment '参数键值',
  config_type       char(1)         default 'N'                comment '系统内置（Y是 N否）',
                            deleted      tinyint(1)  DEFAULT 0 COMMENT '是否删除（0否 1是）',
                            created_by   varchar(64) DEFAULT '' COMMENT '创建人',
                            created_time datetime COMMENT '创建时间',
                            updated_by   varchar(64) DEFAULT '' COMMENT '更新人',
                            updated_time datetime COMMENT '更新时间',
  remark            varchar(500)    default null               comment '备注',
                            PRIMARY KEY (id),
                            UNIQUE KEY uk_config_key (config_key)
) ENGINE = innodb COMMENT = '参数配置表';

-- ----------------------------
-- 初始化-参数配置表数据
-- ----------------------------

INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, created_by, created_time, updated_by, updated_time, remark)
VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', 'admin', SYSDATE(), '', NULL, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, created_by, created_time, updated_by, updated_time, remark)
VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', 'Y', 'admin', SYSDATE(), '', NULL, '初始化密码 123456');
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, created_by, created_time, updated_by, updated_time, remark)
VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', 'Y', 'admin', SYSDATE(), '', NULL, '深色主题theme-dark，浅色主题theme-light');
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, created_by, created_time, updated_by, updated_time, remark)
VALUES (4, '账号自助-验证码开关', 'sys.account.captchaEnabled', 'true', 'Y', 'admin', SYSDATE(), '', NULL, '是否开启验证码功能（true开启，false关闭）');
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, created_by, created_time, updated_by, updated_time, remark)
VALUES (5, '账号自助-是否开启用户注册功能', 'sys.account.registerUser', 'false', 'Y', 'admin', SYSDATE(), '', NULL, '是否开启注册用户功能（true开启，false关闭）');
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, created_by, created_time, updated_by, updated_time, remark)
VALUES (6, '用户登录-黑名单列表', 'sys.login.blackIPList', '', 'Y', 'admin', SYSDATE(), '', NULL, '设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）');
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, created_by, created_time, updated_by, updated_time, remark)
VALUES (7, '用户管理-初始密码修改策略', 'sys.account.initPasswordModify', '1', 'Y', 'admin', SYSDATE(), '', NULL, '0：初始密码修改策略关闭，没有任何提示，1：提醒用户，如果未修改初始密码，则在登录时就会提醒修改密码对话框');
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, created_by, created_time, updated_by, updated_time, remark)
VALUES (8, '用户管理-账号密码更新周期', 'sys.account.passwordValidateDays', '0', 'Y', 'admin', SYSDATE(), '', NULL, '密码更新周期（填写数字，数据初始化值为0不限制，若修改必须为大于0小于365的正整数），如果超过这个周期登录系统时，则在登录时就会提醒修改密码对话框');
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, created_by, created_time, updated_by, updated_time, remark)
VALUES (9, '用户管理-密码字符范围', 'sys.account.chrtype', '0', 'Y', 'admin', SYSDATE(), '', NULL, '默认任意字符范围，0任意（密码可以输入任意字符），1数字（密码只能为0-9数字），2英文字母（密码只能为a-z和A-Z字母），3字母和数字（密码必须包含字母，数字）,4字母数字和特殊字符（目前支持的特殊字符包括：~!@#$%^&*()-=_+）');


-- ----------------------------
-- 14、系统访问记录
-- ----------------------------
drop table if exists sys_logininfor;
create table sys_logininfor (
                                id bigint(20) NOT NULL COMMENT '访问ID',
  user_name      varchar(50)    default ''                comment '用户账号',
  ipaddr         varchar(128)   default ''                comment '登录IP地址',
  login_location varchar(255)   default ''                comment '登录地点',
  browser        varchar(50)    default ''                comment '浏览器类型',
  os             varchar(50)    default ''                comment '操作系统',
  status         char(1)        default '0'               comment '登录状态（0成功 1失败）',
  msg            varchar(255)   default ''                comment '提示消息',
  login_time     datetime                                 comment '访问时间',
                                PRIMARY KEY (id),
  key idx_sys_logininfor_s  (status),
  key idx_sys_logininfor_lt (login_time)
) ENGINE = innodb COMMENT = '系统访问记录';


-- ----------------------------
-- 15、定时任务调度表
-- ----------------------------
drop table if exists sys_job;
create table sys_job (
                         id              bigint(20)   NOT NULL COMMENT '任务ID',
                         job_name        varchar(64)  DEFAULT '' COMMENT '任务名称',
                         job_group       varchar(64)  DEFAULT 'DEFAULT' COMMENT '任务组名',
                         invoke_target   varchar(500) NOT NULL COMMENT '调用目标字符串',
                         cron_expression varchar(255) DEFAULT '' COMMENT 'cron执行表达式',
                         misfire_policy  varchar(20)  DEFAULT '3' COMMENT '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
                         concurrent      char(1)      DEFAULT '1' COMMENT '是否并发执行（0允许 1禁止）',
                         status          char(1)      DEFAULT '0' COMMENT '状态（0正常 1暂停）',
                         deleted         tinyint(1)   DEFAULT 0 COMMENT '是否删除（0否 1是）',
                         created_by      varchar(64)  DEFAULT '' COMMENT '创建人',
                         created_time    datetime COMMENT '创建时间',
                         updated_by      varchar(64)  DEFAULT '' COMMENT '更新人',
                         updated_time    datetime COMMENT '更新时间',
                         remark          varchar(500) DEFAULT NULL COMMENT '备注',
                         PRIMARY KEY (id)
) ENGINE = innodb COMMENT = '定时任务调度表';

INSERT INTO sys_job (id, job_name, job_group, invoke_target, cron_expression, misfire_policy, concurrent, status, created_by, created_time, updated_by, updated_time, remark)
VALUES (1, '系统默认（无参）', 'DEFAULT', 'ryTask.ryNoParams', '0/10 * * * * ?', '3', '1', '1', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_job (id, job_name, job_group, invoke_target, cron_expression, misfire_policy, concurrent, status, created_by, created_time, updated_by, updated_time, remark)
VALUES (2, '系统默认（有参）', 'DEFAULT', 'ryTask.ryParams(\'ry\')', '0/15 * * * * ?', '3', '1', '1', 'admin', SYSDATE(), '', NULL, '');
INSERT INTO sys_job (id, job_name, job_group, invoke_target, cron_expression, misfire_policy, concurrent, status, created_by, created_time, updated_by, updated_time, remark)
VALUES (3, '系统默认（多参）', 'DEFAULT', 'ryTask.ryMultipleParams(\'ry\', true, 2000L, 316.50D, 100)', '0/20 * * * * ?', '3', '1', '1', 'admin', SYSDATE(), '', NULL, '');


-- ----------------------------
-- 16、定时任务调度日志表
-- ----------------------------
drop table if exists sys_job_log;
create table sys_job_log (
                             id             bigint(20)   NOT NULL COMMENT '任务日志ID',
                             job_name       varchar(64)  NOT NULL COMMENT '任务名称',
                             job_group      varchar(64)  NOT NULL COMMENT '任务组名',
                             invoke_target  varchar(500) NOT NULL COMMENT '调用目标字符串',
                             job_message    varchar(500) COMMENT '日志信息',
                             status         char(1)       DEFAULT '0' COMMENT '执行状态（0正常 1失败）',
                             exception_info varchar(2000) DEFAULT '' COMMENT '异常信息',
                             start_time     datetime COMMENT '执行开始时间',
                             end_time       datetime COMMENT '执行结束时间',
                             create_time    datetime COMMENT '创建时间',
                             PRIMARY KEY (id)
) engine=innodb comment = '定时任务调度日志表';


-- ----------------------------
-- 17、通知公告表
-- ----------------------------
drop table if exists sys_notice;
create table sys_notice (
                            id             bigint(20) NOT NULL COMMENT '公告ID',
  notice_title      varchar(50)     not null                   comment '公告标题',
  notice_type       char(1)         not null                   comment '公告类型（1通知 2公告）',
                            notice_content longtext     DEFAULT NULL COMMENT '公告内容',
  status            char(1)         default '0'                comment '公告状态（0正常 1关闭）',
                            deleted        tinyint(1)   DEFAULT 0 COMMENT '是否删除（0否 1是）',
                            created_by     varchar(64)  DEFAULT '' COMMENT '创建人',
                            created_time   datetime COMMENT '创建时间',
                            updated_by     varchar(64)  DEFAULT '' COMMENT '更新人',
                            updated_time   datetime COMMENT '更新时间',
                            remark         varchar(500) DEFAULT NULL COMMENT '备注',
                            PRIMARY KEY (id)
) ENGINE = innodb COMMENT = '通知公告表';

-- ----------------------------
-- 初始化-公告信息表数据
-- ----------------------------
INSERT INTO sys_notice (id, notice_title, notice_type, notice_content, status, created_by, created_time, updated_by, updated_time, remark)
VALUES (1, '温馨提醒：2018-07-01 若依新版本发布啦', '2', '新版本内容', '0', 'admin', SYSDATE(), '', NULL, '管理员');
INSERT INTO sys_notice (id, notice_title, notice_type, notice_content, status, created_by, created_time, updated_by, updated_time, remark)
VALUES (2, '维护通知：2018-07-01 若依系统凌晨维护', '1', '维护内容', '0', 'admin', SYSDATE(), '', NULL, '管理员');
INSERT INTO sys_notice (id, notice_title, notice_type, notice_content, status, created_by, created_time, updated_by, updated_time, remark)
VALUES (3, '若依开源框架介绍', '1',
        '<p><span style=\"color: rgb(230, 0, 0);\">项目介绍</span></p><p><font color=\"#333333\">RuoYi开源项目是为企业用户定制的后台脚手架框架，为企业打造的一站式解决方案，降低企业开发成本，提升开发效率。主要包括用户管理、角色管理、部门管理、菜单管理、参数管理、字典管理、</font><span style=\"color: rgb(51, 51, 51);\">岗位管理</span><span style=\"color: rgb(51, 51, 51);\">、定时任务</span><span style=\"color: rgb(51, 51, 51);\">、</span><span style=\"color: rgb(51, 51, 51);\">服务监控、登录日志、操作日志、代码生成等功能。其中，还支持多数据源、数据权限、国际化、Redis缓存、Docker部署、滑动验证码、第三方认证登录、分布式事务、</span><font color=\"#333333\">分布式文件存储</font><span style=\"color: rgb(51, 51, 51);\">、分库分表处理等技术特点。</span></p><p><img src=\"https://foruda.gitee.com/images/1773931848342439032/a4d22313_1815095.png\" style=\"width: 64px;\"><br></p><p><span style=\"color: rgb(230, 0, 0);\">官网及演示</span></p><p><span style=\"color: rgb(51, 51, 51);\">若依官网地址：&nbsp;</span><a href=\"http://ruoyi.vip\" target=\"_blank\">http://ruoyi.vip</a><a href=\"http://ruoyi.vip\" target=\"_blank\"></a></p><p><span style=\"color: rgb(51, 51, 51);\">若依文档地址：&nbsp;</span><a href=\"http://doc.ruoyi.vip\" target=\"_blank\">http://doc.ruoyi.vip</a><br></p><p><span style=\"color: rgb(51, 51, 51);\">演示地址【不分离版】：&nbsp;</span><a href=\"http://demo.ruoyi.vip\" target=\"_blank\">http://demo.ruoyi.vip</a></p><p><span style=\"color: rgb(51, 51, 51);\">演示地址【分离版本】：&nbsp;</span><a href=\"http://vue.ruoyi.vip\" target=\"_blank\">http://vue.ruoyi.vip</a></p><p><span style=\"color: rgb(51, 51, 51);\">演示地址【微服务版】：&nbsp;</span><a href=\"http://cloud.ruoyi.vip\" target=\"_blank\">http://cloud.ruoyi.vip</a></p><p><span style=\"color: rgb(51, 51, 51);\">演示地址【移动端版】：&nbsp;</span><a href=\"http://h5.ruoyi.vip\" target=\"_blank\">http://h5.ruoyi.vip</a></p><p><br style=\"color: rgb(48, 49, 51); font-family: &quot;Helvetica Neue&quot;, Helvetica, Arial, sans-serif; font-size: 12px;\"></p>',
        '0', 'admin', SYSDATE(), '', NULL, '管理员');


-- ----------------------------
-- 18、公告已读记录表
-- ----------------------------
drop table if exists sys_notice_read;
create table sys_notice_read (
                                 id        bigint(20) NOT NULL COMMENT '已读主键',
                                 notice_id bigint(20) NOT NULL COMMENT '公告id',
  user_id          bigint(20)       not null                   comment '用户id',
  read_time        datetime         not null                   comment '阅读时间',
                                 PRIMARY KEY (id),
  unique key uk_user_notice (user_id, notice_id)   comment '同一用户同一公告只记录一次'
) ENGINE = innodb COMMENT ='公告已读记录表';


-- ----------------------------
-- 19、代码生成业务表
-- ----------------------------
drop table if exists gen_table;
create table gen_table (
  table_id          bigint(20)      not null auto_increment    comment '编号',
  table_name        varchar(200)    default ''                 comment '表名称',
  table_comment     varchar(500)    default ''                 comment '表描述',
  sub_table_name    varchar(64)     default null               comment '关联子表的表名',
  sub_table_fk_name varchar(64)     default null               comment '子表关联的外键名',
  class_name        varchar(100)    default ''                 comment '实体类名称',
  tpl_category      varchar(200)    default 'crud'             comment '使用的模板（crud单表操作 tree树表操作）',
  tpl_web_type      varchar(30)     default ''                 comment '前端模板类型（element-ui模版 element-plus模版）',
  package_name      varchar(100)                               comment '生成包路径',
  module_name       varchar(30)                                comment '生成模块名',
  business_name     varchar(30)                                comment '生成业务名',
  function_name     varchar(50)                                comment '生成功能名',
  function_author   varchar(50)                                comment '生成功能作者',
  form_col_num      int(1)          default 1                  comment '表单布局（单列 双列 三列）',
  gen_type          char(1)         default '0'                comment '生成代码方式（0zip压缩包 1自定义路径）',
  gen_path          varchar(200)    default '/'                comment '生成路径（不填默认项目路径）',
  options           varchar(1000)                              comment '其它生成选项',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time 	    datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (table_id)
) engine=innodb auto_increment=1 comment = '代码生成业务表';


-- ----------------------------
-- 20、代码生成业务表字段
-- ----------------------------
drop table if exists gen_table_column;
create table gen_table_column (
  column_id         bigint(20)      not null auto_increment    comment '编号',
  table_id          bigint(20)                                 comment '归属表编号',
  column_name       varchar(200)                               comment '列名称',
  column_comment    varchar(500)                               comment '列描述',
  column_type       varchar(100)                               comment '列类型',
  java_type         varchar(500)                               comment 'JAVA类型',
  java_field        varchar(200)                               comment 'JAVA字段名',
  is_pk             char(1)                                    comment '是否主键（1是）',
  is_increment      char(1)                                    comment '是否自增（1是）',
  is_required       char(1)                                    comment '是否必填（1是）',
  is_insert         char(1)                                    comment '是否为插入字段（1是）',
  is_edit           char(1)                                    comment '是否编辑字段（1是）',
  is_list           char(1)                                    comment '是否列表字段（1是）',
  is_query          char(1)                                    comment '是否查询字段（1是）',
  query_type        varchar(200)    default 'EQ'               comment '查询方式（等于、不等于、大于、小于、范围）',
  html_type         varchar(200)                               comment '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
  dict_type         varchar(200)    default ''                 comment '字典类型',
  sort              int                                        comment '排序',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time 	    datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (column_id)
) engine=innodb auto_increment=1 comment = '代码生成业务表字段';
