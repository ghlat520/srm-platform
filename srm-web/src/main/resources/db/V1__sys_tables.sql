-- ============================================================
-- SRM Platform — System Management Module DDL
-- Database: MySQL 8.0+ / H2 (compatible syntax)
-- All tables use:
--   id BIGINT PK (Snowflake via MyBatis-Plus ASSIGN_ID)
--   tenant_id BIGINT for multi-tenancy
--   deleted TINYINT for soft-delete (0=active, 1=deleted)
--   created_at / updated_at / created_by / updated_by for audit
-- ============================================================

-- -----------------------------------------------
-- Department (tree structure via parent_id)
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS sys_dept (
    id          BIGINT          NOT NULL COMMENT 'PK (Snowflake)',
    tenant_id   BIGINT          DEFAULT 0 COMMENT 'Tenant ID',
    dept_name   VARCHAR(100)    NOT NULL COMMENT 'Department name',
    parent_id   BIGINT          NOT NULL DEFAULT 0 COMMENT 'Parent dept ID (0 = root)',
    sort        INT             NOT NULL DEFAULT 0 COMMENT 'Display order',
    leader      VARCHAR(50)     COMMENT 'Department leader name',
    phone       VARCHAR(20)     COMMENT 'Department phone',
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0=normal, 1=disabled',
    version     INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '0=active, 1=deleted',
    created_at  DATETIME        COMMENT 'Created timestamp',
    updated_at  DATETIME        COMMENT 'Updated timestamp',
    created_by  BIGINT          COMMENT 'Creator user ID',
    updated_by  BIGINT          COMMENT 'Last updater user ID',
    PRIMARY KEY (id)
);

-- -----------------------------------------------
-- User
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT          NOT NULL COMMENT 'PK (Snowflake)',
    tenant_id   BIGINT          DEFAULT 0 COMMENT 'Tenant ID',
    username    VARCHAR(64)     NOT NULL COMMENT 'Login username (unique)',
    password    VARCHAR(255)    NOT NULL COMMENT 'BCrypt hashed password',
    nickname    VARCHAR(64)     COMMENT 'Display name',
    email       VARCHAR(128)    COMMENT 'Email address',
    phone       VARCHAR(20)     COMMENT 'Phone number',
    avatar      VARCHAR(512)    COMMENT 'Avatar URL',
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0=normal, 1=disabled',
    dept_id     BIGINT          COMMENT 'Department ID (FK sys_dept.id)',
    version     INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '0=active, 1=deleted',
    created_at  DATETIME        COMMENT 'Created timestamp',
    updated_at  DATETIME        COMMENT 'Updated timestamp',
    created_by  BIGINT          COMMENT 'Creator user ID',
    updated_by  BIGINT          COMMENT 'Last updater user ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
);

-- -----------------------------------------------
-- Role
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS sys_role (
    id          BIGINT          NOT NULL COMMENT 'PK (Snowflake)',
    tenant_id   BIGINT          DEFAULT 0 COMMENT 'Tenant ID',
    role_name   VARCHAR(64)     NOT NULL COMMENT 'Role display name',
    role_key    VARCHAR(64)     NOT NULL COMMENT 'Role identifier (e.g. ADMIN)',
    sort        INT             NOT NULL DEFAULT 0 COMMENT 'Display order',
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0=normal, 1=disabled',
    data_scope  TINYINT         NOT NULL DEFAULT 1 COMMENT '1=all 2=custom 3=dept 4=dept+child 5=self',
    version     INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '0=active, 1=deleted',
    created_at  DATETIME        COMMENT 'Created timestamp',
    updated_at  DATETIME        COMMENT 'Updated timestamp',
    created_by  BIGINT          COMMENT 'Creator user ID',
    updated_by  BIGINT          COMMENT 'Last updater user ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
);

-- -----------------------------------------------
-- Menu / Permission
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS sys_menu (
    id          BIGINT          NOT NULL COMMENT 'PK (Snowflake)',
    tenant_id   BIGINT          DEFAULT 0 COMMENT 'Tenant ID',
    menu_name   VARCHAR(64)     NOT NULL COMMENT 'Menu display name',
    parent_id   BIGINT          NOT NULL DEFAULT 0 COMMENT 'Parent menu ID (0 = root)',
    path        VARCHAR(256)    COMMENT 'Route path',
    component   VARCHAR(256)    COMMENT 'Frontend component path',
    menu_type   CHAR(1)         NOT NULL COMMENT 'M=directory C=menu F=button(permission)',
    perms       VARCHAR(128)    COMMENT 'Permission string e.g. sys:user:list',
    icon        VARCHAR(64)     COMMENT 'Icon name',
    sort        INT             NOT NULL DEFAULT 0 COMMENT 'Display order',
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0=normal, 1=disabled',
    visible     TINYINT         NOT NULL DEFAULT 0 COMMENT '0=show, 1=hidden',
    version     INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '0=active, 1=deleted',
    created_at  DATETIME        COMMENT 'Created timestamp',
    updated_at  DATETIME        COMMENT 'Updated timestamp',
    created_by  BIGINT          COMMENT 'Creator user ID',
    updated_by  BIGINT          COMMENT 'Last updater user ID',
    PRIMARY KEY (id)
);

-- -----------------------------------------------
-- Data Dictionary
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS sys_dict (
    id          BIGINT          NOT NULL COMMENT 'PK (Snowflake)',
    tenant_id   BIGINT          DEFAULT 0 COMMENT 'Tenant ID',
    dict_type   VARCHAR(64)     NOT NULL COMMENT 'Dictionary type code',
    dict_label  VARCHAR(128)    NOT NULL COMMENT 'Human-readable label',
    dict_value  VARCHAR(128)    NOT NULL COMMENT 'Stored value',
    sort        INT             NOT NULL DEFAULT 0 COMMENT 'Display order within group',
    status      TINYINT         NOT NULL DEFAULT 0 COMMENT '0=normal, 1=disabled',
    remark      VARCHAR(512)    COMMENT 'Optional remark',
    version     INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '0=active, 1=deleted',
    created_at  DATETIME        COMMENT 'Created timestamp',
    updated_at  DATETIME        COMMENT 'Updated timestamp',
    created_by  BIGINT          COMMENT 'Creator user ID',
    updated_by  BIGINT          COMMENT 'Last updater user ID',
    PRIMARY KEY (id),
    KEY idx_dict_type (dict_type)
);

-- -----------------------------------------------
-- User-Role (join table, no soft-delete)
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS sys_user_role (
    id      BIGINT  NOT NULL COMMENT 'PK (Snowflake)',
    user_id BIGINT  NOT NULL COMMENT 'FK sys_user.id',
    role_id BIGINT  NOT NULL COMMENT 'FK sys_role.id',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
);

-- -----------------------------------------------
-- Role-Menu (join table, no soft-delete)
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS sys_role_menu (
    id      BIGINT  NOT NULL COMMENT 'PK (Snowflake)',
    role_id BIGINT  NOT NULL COMMENT 'FK sys_role.id',
    menu_id BIGINT  NOT NULL COMMENT 'FK sys_menu.id',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id)
);

-- -----------------------------------------------
-- Seed data: default admin user and role
-- Password: admin123 (BCrypt encoded)
-- -----------------------------------------------
INSERT INTO sys_dept (id, dept_name, parent_id, sort, status, deleted, created_at, updated_at)
VALUES (1, 'SRM Platform', 0, 0, 0, 0, NOW(), NOW());

INSERT INTO sys_role (id, role_name, role_key, sort, status, data_scope, deleted, created_at, updated_at)
VALUES (1, 'Administrator', 'ADMIN', 0, 0, 1, 0, NOW(), NOW());

INSERT INTO sys_user (id, username, password, nickname, status, dept_id, deleted, created_at, updated_at)
VALUES (1, 'admin',
        '$2a$10$w0i5i29krM/KRLdEY7vx7e7tyMdPTjjcrb2mrd5zM.XChvOnL7uga',
        'Administrator', 0, 1, 0, NOW(), NOW());

INSERT INTO sys_user_role (id, user_id, role_id) VALUES (1, 1, 1);

-- -----------------------------------------------
-- Sub-departments
-- -----------------------------------------------
INSERT INTO sys_dept (id, dept_name, parent_id, sort, leader, phone, status, deleted, created_at, updated_at) VALUES
(2, '采购部', 1, 1, '张伟', '13800001001', 0, 0, NOW(), NOW()),
(3, '质量部', 1, 2, '李娜', '13800001002', 0, 0, NOW(), NOW()),
(4, '仓储部', 1, 3, '王强', '13800001003', 0, 0, NOW(), NOW()),
(5, '财务部', 1, 4, '赵敏', '13800001004', 0, 0, NOW(), NOW()),
(6, '技术部', 1, 5, '孙磊', '13800001005', 0, 0, NOW(), NOW());

-- -----------------------------------------------
-- Additional roles
-- -----------------------------------------------
INSERT INTO sys_role (id, role_name, role_key, sort, status, data_scope, deleted, created_at, updated_at) VALUES
(2, '采购经理', 'PROCUREMENT_MANAGER', 1, 0, 3, 0, NOW(), NOW()),
(3, '质量工程师', 'QUALITY_ENGINEER', 2, 0, 3, 0, NOW(), NOW()),
(4, '仓库管理员', 'WAREHOUSE_ADMIN', 3, 0, 3, 0, NOW(), NOW()),
(5, '财务专员', 'FINANCE_OFFICER', 4, 0, 3, 0, NOW(), NOW());

-- -----------------------------------------------
-- Additional users (password: 123456 BCrypt encoded)
-- $2a$10$w0i5i29krM/KRLdEY7vx7e7tyMdPTjjcrb2mrd5zM.XChvOnL7uga = admin123
-- -----------------------------------------------
INSERT INTO sys_user (id, username, password, nickname, email, phone, status, dept_id, deleted, created_at, updated_at) VALUES
(2, 'zhangwei',   '$2a$10$w0i5i29krM/KRLdEY7vx7e7tyMdPTjjcrb2mrd5zM.XChvOnL7uga', '张伟',   'zhangwei@srm.com',   '13800001001', 0, 2, 0, NOW(), NOW()),
(3, 'lina',       '$2a$10$w0i5i29krM/KRLdEY7vx7e7tyMdPTjjcrb2mrd5zM.XChvOnL7uga', '李娜',   'lina@srm.com',       '13800001002', 0, 3, 0, NOW(), NOW()),
(4, 'wangqiang',  '$2a$10$w0i5i29krM/KRLdEY7vx7e7tyMdPTjjcrb2mrd5zM.XChvOnL7uga', '王强',   'wangqiang@srm.com',  '13800001003', 0, 4, 0, NOW(), NOW()),
(5, 'zhaomin',    '$2a$10$w0i5i29krM/KRLdEY7vx7e7tyMdPTjjcrb2mrd5zM.XChvOnL7uga', '赵敏',   'zhaomin@srm.com',    '13800001004', 0, 5, 0, NOW(), NOW()),
(6, 'sunlei',     '$2a$10$w0i5i29krM/KRLdEY7vx7e7tyMdPTjjcrb2mrd5zM.XChvOnL7uga', '孙磊',   'sunlei@srm.com',     '13800001005', 0, 6, 0, NOW(), NOW()),
(7, 'liuyang',    '$2a$10$w0i5i29krM/KRLdEY7vx7e7tyMdPTjjcrb2mrd5zM.XChvOnL7uga', '刘洋',   'liuyang@srm.com',    '13800001006', 0, 2, 0, NOW(), NOW()),
(8, 'chenxiao',   '$2a$10$w0i5i29krM/KRLdEY7vx7e7tyMdPTjjcrb2mrd5zM.XChvOnL7uga', '陈晓',   'chenxiao@srm.com',   '13800001007', 0, 3, 0, NOW(), NOW());

INSERT INTO sys_user_role (id, user_id, role_id) VALUES
(2, 2, 2),
(3, 3, 3),
(4, 4, 4),
(5, 5, 5),
(6, 6, 2),
(7, 7, 2),
(8, 8, 3);
