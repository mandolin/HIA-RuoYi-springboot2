-- V8: 请假与报销业务表（W-hry-P14）
-- 来源：HIA-ASPNETPortal src/Setup/PortalBiz_LeaveRequests.sql、PortalBiz_ExpenseReimbursements.sql，按 MySQL 5.7 与 C-04 转换。
-- 转换原则：UserId 由旧 Portal_Users 改指若依 sys_user；SQL Server 类型转 MySQL 5.7；
--   CHECK 不写（5.7 忽略，天数>0、日期顺序、金额>0 留应用层）；状态默认 Pending，模块内无审批；
--   只建结构，不复制样例请假/报销数据；待办投影与事件写入由应用层实现。

-- 1. 请假申请
CREATE TABLE IF NOT EXISTS PortalBiz_LeaveRequests (
    request_id      BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id         BIGINT(20)    NOT NULL COMMENT '申请人，指向 sys_user（C-04）',
    leave_type      VARCHAR(20)   NOT NULL COMMENT '假别键',
    start_date      DATE          NOT NULL COMMENT '开始日期',
    end_date        DATE          NOT NULL COMMENT '结束日期，>= 开始日期由应用层校验',
    days            DECIMAL(5,1)  NOT NULL COMMENT '天数，>0 由应用层校验',
    reason          VARCHAR(500)  NOT NULL COMMENT '事由',
    attachment_name VARCHAR(260)  NULL COMMENT '附件名，不存内容与路径',
    status          VARCHAR(16)   NOT NULL DEFAULT 'Pending' COMMENT '状态，默认 Pending；模块内无审批',
    created_utc     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    row_version     BIGINT(20)    NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (request_id),
    KEY ix_leave_requests_user (user_id, created_utc),
    CONSTRAINT fk_leave_requests_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请；低敏字段，校验在应用层';

-- 2. 费用报销
CREATE TABLE IF NOT EXISTS PortalBiz_ExpenseReimbursements (
    request_id      BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id         BIGINT(20)    NOT NULL COMMENT '申请人，指向 sys_user（C-04）',
    category        VARCHAR(20)   NOT NULL COMMENT '类别键',
    amount          DECIMAL(12,2) NOT NULL COMMENT '金额，>0 由应用层校验',
    reason          VARCHAR(500)  NOT NULL COMMENT '事由',
    attachment_name VARCHAR(260)  NULL COMMENT '发票附件名，不存内容与路径',
    status          VARCHAR(16)   NOT NULL DEFAULT 'Pending' COMMENT '状态，默认 Pending；模块内无审批',
    created_utc     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    row_version     BIGINT(20)    NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (request_id),
    KEY ix_expense_reimbursements_user (user_id, created_utc),
    CONSTRAINT fk_expense_reimbursements_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用报销；低敏字段，校验在应用层';
