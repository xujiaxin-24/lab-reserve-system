-- =============================================================
-- 实验室预约审批系统 —— 种子数据脚本 data.sql
-- 演示账号（密码均为 BCrypt 哈希）：
--   超级管理员 admin / admin123
--   实验室管理员 teacher / teacher123
--   普通学生 student / student123
-- =============================================================
USE lab_reserve;

-- -------------------------------------------------------------
-- 角色（3 个）
-- -------------------------------------------------------------
INSERT INTO sys_role (id, role_name, role_code, description) VALUES
(1, '超级管理员', 'ROLE_SUPER_ADMIN', '拥有系统全部权限，负责用户/角色/权限管理'),
(2, '实验室管理员', 'ROLE_LAB_ADMIN', '负责实验室、设备管理及预约审批'),
(3, '普通学生', 'ROLE_STUDENT', '提交预约、查看自己的预约记录');

-- -------------------------------------------------------------
-- 权限（接口/操作级）
-- -------------------------------------------------------------
INSERT INTO sys_permission (id, perm_name, perm_code, perm_type, description) VALUES
(1,  '用户查询', 'user:list', 'operation', '查询用户列表'),
(2,  '用户管理', 'user:manage', 'operation', '用户增删改查、禁用启用、分配角色'),
(3,  '角色查询', 'role:list', 'operation', '查询角色列表'),
(4,  '角色管理', 'role:manage', 'operation', '角色增删改查、分配权限'),
(5,  '权限查询', 'perm:list', 'operation', '查询权限列表'),
(6,  '实验室查询', 'lab:list', 'operation', '查询实验室'),
(7,  '实验室管理', 'lab:manage', 'operation', '实验室增删改查'),
(8,  '设备查询', 'device:list', 'operation', '查询设备'),
(9,  '设备管理', 'device:manage', 'operation', '设备增删改查'),
(10, '预约创建', 'reservation:create', 'operation', '提交预约'),
(11, '预约查询', 'reservation:list', 'operation', '查询预约列表'),
(12, '预约审批', 'reservation:approve', 'operation', '审批预约（通过/驳回/完成）'),
(13, '预约删除', 'reservation:delete', 'operation', '删除自己的预约');

-- -------------------------------------------------------------
-- 用户（3 个演示账号）
-- -------------------------------------------------------------
INSERT INTO sys_user (id, username, password, nickname, email, phone, enabled) VALUES
(1, 'admin',   '$2a$10$40qjas5fx/RAkABwLdzRjuZhYH1.o6cGAGfKwImYTnYGAiH8G7Ddu', '系统管理员', 'admin@lab.com',   '13800000001', 1),
(2, 'teacher', '$2a$10$NYkS6fAXFnsDvyGus/Efw.2YQv5TbESV/N9xIbMei3yZ0qdJ38BAW', '王老师',     'teacher@lab.com', '13800000002', 1),
(3, 'student', '$2a$10$rgm6a5FztXRK6/z8XGOWu.Lq6sapY6pI9qkMPXbpdJmku2oLjSfoq', '李同学',     'student@lab.com', '13800000003', 1);

-- -------------------------------------------------------------
-- 用户-角色关联
-- -------------------------------------------------------------
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),  -- admin -> 超级管理员
(2, 2),  -- teacher -> 实验室管理员
(3, 3);  -- student -> 普通学生

-- -------------------------------------------------------------
-- 角色-权限关联
--   超级管理员：全部权限
--   实验室管理员：实验室/设备管理 + 预约审批/查询
--   普通学生：实验室/设备查询 + 预约创建/查询/删除
-- -------------------------------------------------------------
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
-- 超级管理员（1-13 全部）
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),
-- 实验室管理员
(2,6),(2,7),(2,8),(2,9),(2,11),(2,12),
-- 普通学生
(3,6),(3,8),(3,10),(3,11),(3,13);

-- -------------------------------------------------------------
-- 实验室（3 间）
-- -------------------------------------------------------------
INSERT INTO biz_lab (id, lab_name, location, capacity, description, enabled) VALUES
(1, '物联网感知实验室', '实训楼 301', 40, '配备各类传感器、嵌入式开发板', 1),
(2, '软件工程实验室', '实训楼 302', 60, '高性能计算机，可运行各类开发环境', 1),
(3, '网络通信实验室', '实训楼 303', 30, '网络设备与通信实验', 1);

-- -------------------------------------------------------------
-- 设备（6 台）
-- -------------------------------------------------------------
INSERT INTO biz_device (id, lab_id, device_name, device_no, status) VALUES
(1, 1, '温湿度传感器套件', 'IOT-001', 'IDLE'),
(2, 1, 'STM32 开发板',     'IOT-002', 'IDLE'),
(3, 2, '高性能工作站',     'SE-001',  'IDLE'),
(4, 2, '开发服务器',       'SE-002',  'IDLE'),
(5, 3, '路由器',           'NET-001', 'IDLE'),
(6, 3, '交换机',           'NET-002', 'IDLE');

-- -------------------------------------------------------------
-- 预约单（2 条示例，展示不同状态）
-- -------------------------------------------------------------
INSERT INTO biz_reservation (id, user_id, lab_id, title, start_time, end_time, purpose, status, approver_id, approve_comment) VALUES
(1, 3, 1, '物联网课程实验', '2026-12-29 09:00:00', '2026-12-29 11:00:00', '完成《智能工业物联网技术》传感器实验', 'APPROVED', 2, '同意，注意爱护设备'),
(2, 3, 2, '软件课程设计',   '2026-12-30 14:00:00', '2026-12-30 17:00:00', '完成 Java 课程设计开发', 'PENDING', NULL, NULL);

INSERT INTO biz_reservation_device (reservation_id, device_id) VALUES
(1, 1),
(1, 2),
(2, 3);
