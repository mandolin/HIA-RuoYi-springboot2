-- V4: 员工、绑定、资料确认与更正、参考数据（W-hry-P10）
-- 来源：HIA-ASPNETPortal src/Setup 五张源表，按 MySQL 5.7 与 W-hry-P7 裁定转换。
-- 转换原则：员工独立实体、不动若依 sys_user（C-04/C-05）；用户外键统一指向 sys_user(user_id)；
--   SQL Server 类型转 MySQL 5.7；CHECK 不写（5.7 忽略，规则留应用层）；不复制高敏个人信息与凭据。

-- 1. 员工独立实体（低敏主数据，不含手机号/身份证号/薪资）
CREATE TABLE IF NOT EXISTS PortalBiz_Employees (
    employee_id         BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '内部主键',
    employee_code       VARCHAR(64)  NOT NULL COMMENT '工号，唯一，非空白由应用层校验',
    display_name        VARCHAR(150) NOT NULL COMMENT '显示名，非空白由应用层校验',
    preferred_name      VARCHAR(100) NULL COMMENT '偏好名',
    work_email          VARCHAR(256) NULL COMMENT '工作邮箱',
    organization_unit_id BIGINT(20)  NULL COMMENT '组织单元，指向 V3',
    employment_status   VARCHAR(40)  NOT NULL DEFAULT 'Active' COMMENT '四值：Active/Pending/Suspended/Left',
    joined_utc          DATETIME     NULL COMMENT '入职时间',
    left_utc            DATETIME     NULL COMMENT '离职时间，Left 状态必填（应用层）',
    source_system       VARCHAR(80)  NOT NULL DEFAULT 'Portal' COMMENT '来源系统',
    created_utc         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by          VARCHAR(100) NULL COMMENT '创建人',
    updated_utc         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    updated_by          VARCHAR(100) NULL COMMENT '更新人',
    row_version         BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (employee_id),
    UNIQUE KEY uq_employees_code (employee_code),
    KEY ix_employees_org_status (organization_unit_id, employment_status, display_name),
    KEY ix_employees_work_email (work_email),
    CONSTRAINT fk_employees_org FOREIGN KEY (organization_unit_id)
        REFERENCES PortalBiz_OrganizationUnits (organization_unit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工独立实体，低敏主数据';

-- 2. 用户—员工绑定（一账号一 Active 员工、一员工一 Active 账号由应用层保证）
CREATE TABLE IF NOT EXISTS PortalBiz_UserEmployeeBindings (
    binding_id       BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '绑定事件主键',
    user_id          BIGINT(20)   NOT NULL COMMENT '映射 sys_user.user_id',
    employee_id      BIGINT(20)   NOT NULL COMMENT '员工',
    binding_status   VARCHAR(40)  NOT NULL DEFAULT 'Active' COMMENT '四值：Active/Pending/Disabled/Ended',
    bound_utc        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
    bound_by         VARCHAR(100) NULL COMMENT '绑定人',
    ended_utc        DATETIME     NULL COMMENT '结束时间，Ended 状态必填（应用层）',
    ended_by         VARCHAR(100) NULL COMMENT '解除人',
    reason           VARCHAR(200) NULL COMMENT '原因',
    updated_utc      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    updated_by       VARCHAR(100) NULL COMMENT '更新人',
    row_version      BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (binding_id),
    KEY ix_bindings_status (binding_status, employee_id, user_id),
    KEY ix_bindings_user (user_id, binding_status),
    KEY ix_bindings_employee (employee_id, binding_status),
    CONSTRAINT fk_bindings_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_bindings_employee FOREIGN KEY (employee_id) REFERENCES PortalBiz_Employees (employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户—员工绑定，Active 唯一由应用层保证';

-- 3. 员工资料只读确认（追加式，低敏快照）
CREATE TABLE IF NOT EXISTS PortalBiz_EmployeeProfileConfirmations (
    confirmation_id                 BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '追加式主键',
    employee_id                     BIGINT(20) NOT NULL COMMENT '员工',
    user_id                         BIGINT(20) NOT NULL COMMENT '映射 sys_user.user_id',
    binding_id                      BIGINT(20) NOT NULL COMMENT '绑定',
    confirmed_utc                   DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '确认时间',
    confirmed_by                    VARCHAR(100) NOT NULL COMMENT '确认人',
    snapshot_employee_code          VARCHAR(64)  NOT NULL COMMENT '工号快照',
    snapshot_display_name           VARCHAR(150) NOT NULL COMMENT '显示名快照',
    snapshot_preferred_name         VARCHAR(100) NULL COMMENT '偏好名快照',
    snapshot_work_email             VARCHAR(256) NULL COMMENT '工作邮箱快照',
    snapshot_organization_display_name VARCHAR(150) NULL COMMENT '组织显示名快照',
    row_version                     BIGINT(20) NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (confirmation_id),
    KEY ix_confirmations_emp_user (employee_id, user_id, confirmed_utc, confirmation_id),
    KEY ix_confirmations_user (user_id, confirmed_utc, confirmation_id),
    CONSTRAINT fk_confirmations_employee FOREIGN KEY (employee_id) REFERENCES PortalBiz_Employees (employee_id),
    CONSTRAINT fk_confirmations_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_confirmations_binding FOREIGN KEY (binding_id) REFERENCES PortalBiz_UserEmployeeBindings (binding_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工资料只读确认，追加式低敏快照';

-- 4. 员工资料更正申请（字段白名单，只提交不直接改主数据）
CREATE TABLE IF NOT EXISTS PortalBiz_EmployeeProfileCorrectionRequests (
    request_id             BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '追加式主键',
    employee_id            BIGINT(20)   NOT NULL COMMENT '员工',
    user_id                BIGINT(20)   NOT NULL COMMENT '映射 sys_user.user_id',
    binding_id             BIGINT(20)   NOT NULL COMMENT '绑定',
    submitted_utc          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    submitted_by           VARCHAR(100) NOT NULL COMMENT '提交人',
    field_name             VARCHAR(100) NOT NULL COMMENT '四值白名单，应用层校验',
    current_value_snapshot VARCHAR(512) NULL COMMENT '当前值快照',
    proposed_value         VARCHAR(512) NOT NULL COMMENT '拟改值',
    request_note           VARCHAR(1000) NULL COMMENT '申请说明',
    request_status         VARCHAR(20)  NOT NULL DEFAULT 'Submitted' COMMENT '四值：Submitted/Reviewed/Closed/Rejected',
    reviewed_utc           DATETIME     NULL COMMENT '审核时间',
    reviewed_by            VARCHAR(100) NULL COMMENT '审核人',
    review_note            VARCHAR(1000) NULL COMMENT '审核说明',
    row_version            BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (request_id),
    KEY ix_corrections_status (request_status, submitted_utc, request_id),
    KEY ix_corrections_emp_user (employee_id, user_id, submitted_utc, request_id),
    CONSTRAINT fk_corrections_employee FOREIGN KEY (employee_id) REFERENCES PortalBiz_Employees (employee_id),
    CONSTRAINT fk_corrections_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_corrections_binding FOREIGN KEY (binding_id) REFERENCES PortalBiz_UserEmployeeBindings (binding_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工资料更正申请，只提交不直接改主数据';

-- 5. 受治理参考数据（复合业务键唯一；已使用键只停用、禁删禁改名禁复用，由应用层治理）
CREATE TABLE IF NOT EXISTS PortalBiz_ReferenceData (
    reference_data_id BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '内部主键',
    reference_set_key VARCHAR(80)  NOT NULL COMMENT '参考集键',
    value_key         VARCHAR(80)  NOT NULL COMMENT '值键',
    display_name      VARCHAR(120) NOT NULL COMMENT '显示名',
    description       VARCHAR(500) NULL COMMENT '说明',
    sort_order        INT          NOT NULL DEFAULT 0 COMMENT '排序',
    is_active         TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '启用',
    is_system_seed    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '系统种子标记',
    created_utc       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by        VARCHAR(100) NOT NULL COMMENT '创建人',
    updated_utc       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    updated_by        VARCHAR(100) NOT NULL COMMENT '更新人',
    row_version       BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (reference_data_id),
    UNIQUE KEY ux_reference_data_set_value (reference_set_key, value_key),
    KEY ix_reference_data_set_active_order (reference_set_key, is_active, sort_order, value_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='受治理参考数据目录，低敏稳定键';

-- 5b. 系统 seed：6 条低敏参考选项（协作类型 4、优先级 2），WHERE NOT EXISTS 保护已维护项
INSERT INTO PortalBiz_ReferenceData
    (reference_set_key, value_key, display_name, description, sort_order, is_active, is_system_seed,
     created_utc, created_by, updated_utc, updated_by)
SELECT seed.sk, seed.vk, seed.dn, seed.ds, seed.so, 1, 1,
       CURRENT_TIMESTAMP, 'P23.2 Seed', CURRENT_TIMESTAMP, 'P23.2 Seed'
FROM (
    SELECT 'CollaborationItemType' AS sk, 'General' AS vk, '通用协同' AS dn, '适用于未分类的低敏协同事项。' AS ds, 10 AS so UNION ALL
    SELECT 'CollaborationItemType', 'Content', '资料/内容协同', '适用于资料和内容类低敏协同事项。', 20 UNION ALL
    SELECT 'CollaborationItemType', 'Operations', '资源/运维协同', '适用于资源和运维类低敏协同事项。', 30 UNION ALL
    SELECT 'CollaborationItemType', 'Workflow', '业务流程协同', '适用于业务流程类低敏协同事项。', 40 UNION ALL
    SELECT 'CollaborationPriority', 'Normal', '普通', '默认处理优先级。', 10 UNION ALL
    SELECT 'CollaborationPriority', 'Important', '重要', '需要优先处理的低敏事项。', 20
) AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM PortalBiz_ReferenceData e
    WHERE e.reference_set_key = seed.sk AND e.value_key = seed.vk
);
