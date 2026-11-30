-- V7: 业务申请表与工作流事件表（W-hry-P13）
-- 来源：HIA-ASPNETPortal src/Setup/PortalBiz_BusinessApplications.sql、PortalBiz_WorkflowEvents.sql，按 MySQL 5.7 与 C-04 转换。
-- 转换原则：申请人/审核人/操作者外键由旧 Portal_Users 改指若依 sys_user；员工与组织外键指向 V3/V4；
--   SQL Server 类型转 MySQL 5.7；CHECK 不写（5.7 忽略，状态/动作/配对规则留应用层）；
--   只建结构，不复制样例申请与事件数据；状态机守卫与事件写入由 Java 应用层实现。

-- 1. 抽象业务申请表
CREATE TABLE IF NOT EXISTS PortalBiz_BusinessApplications (
    application_id       BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '技术主键',
    application_code     VARCHAR(40)  NOT NULL COMMENT '业务稳定键，唯一',
    title                VARCHAR(200) NOT NULL COMMENT '标题，非空白由应用层校验',
    category_key         VARCHAR(80)  NULL COMMENT '类别键，可空但非空白',
    summary              VARCHAR(500) NULL COMMENT '低敏摘要',
    body                 TEXT         NULL COMMENT '低敏正文，不存附件/凭据',
    applicant_user_id    BIGINT(20)   NOT NULL COMMENT '申请人，指向 sys_user（C-04）',
    applicant_employee_id BIGINT(20)  NULL COMMENT '申请员工，指向 V4',
    organization_unit_id BIGINT(20)   NULL COMMENT '组织单元，指向 V3',
    review_role_key      VARCHAR(120) NOT NULL COMMENT '审核角色键，非空白由应用层校验',
    application_status   VARCHAR(20)  NOT NULL DEFAULT 'Submitted' COMMENT '八值：Draft/Submitted/InReview/Returned/Approved/Rejected/Withdrawn/Closed',
    submitted_utc        DATETIME     NULL COMMENT '提交时间',
    reviewed_utc         DATETIME     NULL COMMENT '审核时间；终态必填由应用层校验',
    reviewed_by_user_id  BIGINT(20)   NULL COMMENT '审核人，指向 sys_user（C-04）',
    review_comment       VARCHAR(1000) NULL COMMENT '最近审核意见，低敏',
    created_utc          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by           VARCHAR(100) NOT NULL COMMENT '创建人，非空白由应用层校验',
    updated_utc          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    updated_by           VARCHAR(100) NOT NULL COMMENT '更新人，非空白由应用层校验',
    row_version          BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (application_id),
    UNIQUE KEY uq_business_applications_code (application_code),
    KEY ix_business_applications_status (application_status, submitted_utc, application_id),
    KEY ix_business_applications_applicant (applicant_user_id, submitted_utc, application_id),
    KEY ix_business_applications_employee (applicant_employee_id),
    KEY ix_business_applications_org (organization_unit_id),
    CONSTRAINT fk_business_applications_applicant_user FOREIGN KEY (applicant_user_id) REFERENCES sys_user(user_id),
    CONSTRAINT fk_business_applications_reviewer_user FOREIGN KEY (reviewed_by_user_id) REFERENCES sys_user(user_id),
    CONSTRAINT fk_business_applications_employee FOREIGN KEY (applicant_employee_id) REFERENCES PortalBiz_Employees(employee_id),
    CONSTRAINT fk_business_applications_org FOREIGN KEY (organization_unit_id) REFERENCES PortalBiz_OrganizationUnits(organization_unit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抽象业务申请；八状态字段，迁移守卫由应用层实现';

-- 2. 工作流事件表（每次状态迁移必写）
CREATE TABLE IF NOT EXISTS PortalBiz_WorkflowEvents (
    workflow_event_id BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '事件主键，稳定时序',
    business_kind     VARCHAR(80)  NOT NULL COMMENT '业务类型键，如 BusinessApplication',
    business_id       VARCHAR(80)  NOT NULL COMMENT '业务对象标识，取 application_code',
    occurred_utc      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
    action_key        VARCHAR(40)  NOT NULL COMMENT '动作键八值：CreateDraft/Submit/Claim/Approve/Return/Reject/Withdraw/Close',
    actor_user_id     BIGINT(20)   NULL COMMENT '操作者，指向 sys_user；空值表示系统动作',
    actor_name        VARCHAR(100) NOT NULL COMMENT '操作者展示名，非空',
    from_status       VARCHAR(20)  NULL COMMENT '前状态，八值白名单应用层校验',
    to_status         VARCHAR(20)  NULL COMMENT '后状态，八值白名单应用层校验',
    comment           VARCHAR(1000) NULL COMMENT '意见，可空但非空白',
    event_data_json   TEXT         NULL COMMENT '低敏事件摘要 JSON，合法性由应用层校验',
    row_version       BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (workflow_event_id),
    KEY ix_workflow_events_business (business_kind, business_id, occurred_utc, workflow_event_id),
    KEY ix_workflow_events_actor (actor_user_id),
    CONSTRAINT fk_workflow_events_actor_user FOREIGN KEY (actor_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流事件；迁移必写，不建第二套审计链';
