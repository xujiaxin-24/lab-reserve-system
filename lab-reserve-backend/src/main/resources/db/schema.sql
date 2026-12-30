-- =============================================================
-- 实验室预约审批系统 —— 建表脚本 schema.sql
-- 数据库：lab_reserve  (MySQL 8.x, utf8mb4)
-- 表总数：9 张（RBAC 5 张 + 业务 4 张）
-- =============================================================

CREATE DATABASE IF NOT EXISTS lab_reserve DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lab_reserve;

-- -------------------------------------------------------------
-- RBAC 五表：用户 / 角色 / 权限 / 用户-角色 / 角色-权限
-- -------------------------------------------------------------

-- 1. 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名（唯一）',
    password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt 哈希）',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    enabled     TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用：1启用 0禁用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- 2. 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名',
    role_code   VARCHAR(50)  NOT NULL COMMENT '角色编码（如 ROLE_ADMIN）',
    description VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 3. 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    perm_name   VARCHAR(50)  NOT NULL COMMENT '权限名称',
    perm_code   VARCHAR(100) NOT NULL COMMENT '权限编码（如 lab:create）',
    perm_type   VARCHAR(20)  NOT NULL DEFAULT 'operation' COMMENT '类型：operation 接口/操作级',
    description VARCHAR(200) DEFAULT NULL COMMENT '权限描述',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_perm_code (perm_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- 4. 用户-角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户-角色关联表';

-- 5. 角色-权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_id       BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_perm (role_id, permission_id),
    KEY idx_role_id (role_id),
    KEY idx_perm_id (permission_id),
    CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE,
    CONSTRAINT fk_rp_perm FOREIGN KEY (permission_id) REFERENCES sys_permission (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色-权限关联表';

-- -------------------------------------------------------------
-- 业务表：实验室 / 设备 / 预约单（含状态流转）/ 设备-预约关联
-- -------------------------------------------------------------

-- 6. 实验室表
CREATE TABLE IF NOT EXISTS biz_lab (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    lab_name    VARCHAR(100) NOT NULL COMMENT '实验室名称',
    location    VARCHAR(200) DEFAULT NULL COMMENT '位置',
    capacity    INT          NOT NULL DEFAULT 0 COMMENT '容纳人数',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述',
    enabled     TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否可用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_lab_name (lab_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实验室表';

-- 7. 设备表
CREATE TABLE IF NOT EXISTS biz_device (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    lab_id      BIGINT       NOT NULL COMMENT '所属实验室ID',
    device_name VARCHAR(100) NOT NULL COMMENT '设备名称',
    device_no   VARCHAR(50)  DEFAULT NULL COMMENT '设备编号',
    status      VARCHAR(20)  NOT NULL DEFAULT 'IDLE' COMMENT '状态：IDLE空闲 IN_USE使用中 MAINTENANCE维修',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_device_lab (lab_id),
    CONSTRAINT fk_device_lab FOREIGN KEY (lab_id) REFERENCES biz_lab (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备表';

-- 8. 预约单表（含状态流转：PENDING -> APPROVED/REJECTED -> COMPLETED）
CREATE TABLE IF NOT EXISTS biz_reservation (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL COMMENT '预约人用户ID',
    lab_id      BIGINT       NOT NULL COMMENT '实验室ID',
    title       VARCHAR(200) NOT NULL COMMENT '预约事由/主题',
    start_time  DATETIME     NOT NULL COMMENT '开始时间',
    end_time    DATETIME     NOT NULL COMMENT '结束时间',
    purpose     VARCHAR(500) DEFAULT NULL COMMENT '用途说明',
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待审批 APPROVED已通过 REJECTED已驳回 COMPLETED已完成',
    approver_id BIGINT       DEFAULT NULL COMMENT '审批人用户ID',
    approve_comment VARCHAR(500) DEFAULT NULL COMMENT '审批意见',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_res_user (user_id),
    KEY idx_res_lab (lab_id),
    KEY idx_res_status (status),
    CONSTRAINT fk_res_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_res_lab FOREIGN KEY (lab_id) REFERENCES biz_lab (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约单表';

-- 9. 预约-设备关联表（多对多）
CREATE TABLE IF NOT EXISTS biz_reservation_device (
    id             BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    reservation_id BIGINT NOT NULL COMMENT '预约单ID',
    device_id      BIGINT NOT NULL COMMENT '设备ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_res_device (reservation_id, device_id),
    KEY idx_res_id (reservation_id),
    KEY idx_device_id (device_id),
    CONSTRAINT fk_rd_res FOREIGN KEY (reservation_id) REFERENCES biz_reservation (id) ON DELETE CASCADE,
    CONSTRAINT fk_rd_device FOREIGN KEY (device_id) REFERENCES biz_device (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约-设备关联表';
