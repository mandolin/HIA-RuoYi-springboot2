-- V3: 身份与组织独立表（W-hry-P9）
-- 来源：HIA-ASPNETPortal src/Setup 下 PortalBiz_UserProfiles.sql、PortalBiz_OrganizationUnits.sql、
--       Portal_UserCredentials.sql（含 Portal_UserSecurityStates），按 MySQL 5.7 与 W-hry-P7 裁定转换。
-- 转换原则：
--   1. 外键目标由旧 Portal_Users 改为若依 sys_user（C-04：不照搬旧账号三表，避免双身份源）。
--   2. SQL Server 类型转 MySQL 5.7：NVARCHAR->VARCHAR、DATETIME2->DATETIME、BIT->TINYINT(1)、ROWVERSION->BIGINT。
--   3. MySQL 5.7 忽略 CHECK（W-hry-P8-CHECK实测记录），所有白名单/非空/禁自父规则留应用层校验，此处不写 CHECK。
--   4. 不复制任何凭据数据、样例数据或旧账号数据；只建结构。

-- 业务用户档案：登录展示与账号状态扩展，不改 sys_user
CREATE TABLE IF NOT EXISTS PortalBiz_UserProfiles (
    user_id          BIGINT(20)   NOT NULL COMMENT '映射 sys_user.user_id',
    login_name       VARCHAR(100) NOT NULL COMMENT '登录名，唯一',
    display_name     VARCHAR(150) NULL COMMENT '展示名',
    nickname         VARCHAR(100) NULL COMMENT '昵称',
    preferred_email  VARCHAR(256) NULL COMMENT '偏好邮箱，非空时唯一（应用层保证）',
    status           VARCHAR(40)  NOT NULL DEFAULT 'Active' COMMENT '六值白名单，应用层校验',
    status_reason    VARCHAR(200) NULL COMMENT '状态原因',
    created_utc      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by       VARCHAR(100) NULL COMMENT '创建人',
    updated_utc      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    updated_by       VARCHAR(100) NULL COMMENT '更新人',
    row_version      BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_user_profiles_login_name (login_name),
    KEY ix_user_profiles_preferred_email (preferred_email),
    CONSTRAINT fk_user_profiles_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务用户档案，独占登录展示与账号状态扩展';

-- 组织单元：单父级树，与若依 sys_dept 语义不同（C-06 独立建表）
CREATE TABLE IF NOT EXISTS PortalBiz_OrganizationUnits (
    organization_unit_id        BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '内部主键',
    parent_organization_unit_id BIGINT(20)   NULL COMMENT '单父级，禁自父由应用层校验',
    organization_code           VARCHAR(100) NULL COMMENT '组织编码，非空时唯一',
    display_name                VARCHAR(150) NOT NULL COMMENT '显示名，非空非空白由应用层校验',
    sort_order                  INT          NOT NULL DEFAULT 0 COMMENT '排序',
    is_active                   TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '启用标志',
    created_utc                 DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by                  VARCHAR(100) NULL COMMENT '创建人',
    updated_utc                 DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    updated_by                  VARCHAR(100) NULL COMMENT '更新人',
    row_version                 BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (organization_unit_id),
    UNIQUE KEY ux_organization_units_code (organization_code),
    KEY ix_organization_units_parent_sort (parent_organization_unit_id, sort_order, display_name),
    CONSTRAINT fk_organization_units_parent FOREIGN KEY (parent_organization_unit_id)
        REFERENCES PortalBiz_OrganizationUnits (organization_unit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织单元单父级树，独立于部门 sys_dept';

-- 用户凭据：独立凭据材料，不复制任何哈希与盐
CREATE TABLE IF NOT EXISTS Portal_UserCredentials (
    user_id            BIGINT(20)    NOT NULL COMMENT '映射 sys_user.user_id',
    credential_version INT           NOT NULL DEFAULT 1 COMMENT '版本>0 由应用层校验',
    password_format    VARCHAR(40)   NOT NULL COMMENT '格式标识',
    password_hash      VARBINARY(64) NOT NULL COMMENT '哈希，非空由应用层校验',
    password_salt      VARBINARY(32) NOT NULL COMMENT '盐，非空由应用层校验',
    iteration_count    INT           NOT NULL COMMENT '迭代次数>0 由应用层校验',
    created_utc        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_utc        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    last_verified_utc  DATETIME      NULL COMMENT '最后验证时间',
    legacy_upgraded_utc DATETIME     NULL COMMENT '旧凭据升级时间',
    requires_reset     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '是否要求重置',
    reset_reason       VARCHAR(100)  NULL COMMENT '重置原因',
    row_version        BIGINT(20)    NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (user_id),
    CONSTRAINT fk_user_credentials_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户凭据材料，独立表，无初始数据';

-- 用户安全状态：使角色/绑定/凭据变化可让旧票据失效
CREATE TABLE IF NOT EXISTS Portal_UserSecurityStates (
    user_id         BIGINT(20)   NOT NULL COMMENT '映射 sys_user.user_id',
    security_version BIGINT(20)  NOT NULL DEFAULT 1 COMMENT '版本>=0 由应用层校验',
    changed_utc     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
    change_reason   VARCHAR(100) NOT NULL DEFAULT 'LegacySeed' COMMENT '低敏变更原因',
    row_version     BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (user_id),
    CONSTRAINT fk_user_security_states_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户安全版本，独立于密码材料';
