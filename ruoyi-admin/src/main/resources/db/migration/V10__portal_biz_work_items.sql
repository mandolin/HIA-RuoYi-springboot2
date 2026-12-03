-- V10: 待办主表与待办事件表（W-hry-P16）
-- 来源：HIA-ASPNETPortal src/Setup/PortalBiz_WorkItems.sql、PortalBiz_WorkItemEvents.sql，按 MySQL 5.7 与 C-04 转换。
-- 转换原则：指派用户与操作者外键由旧 Portal_Users 改指若依 sys_user；SQL Server 类型转 MySQL 5.7；
--   CHECK 不写（5.7 忽略，五状态、事件类型、指派与完成状态配对规则留应用层）；
--   只建结构，不复制样例待办与事件数据；投影、审计与旁路写入由 Java 应用层实现。
-- 关键差异：源 UX_PortalBiz_WorkItems_ActiveBusiness 是 WHERE status IN (Open, InProgress) 过滤唯一索引，
--   MySQL 5.7 无部分索引，改用生成列 active_business_key（活动状态取业务键，非活动为 NULL）+ 普通唯一索引；
--   已用临时表实测：活动对象重复返回 1062，非活动行与不同业务对象可共存。
-- 其余过滤索引改用前导列相同的普通复合索引。

-- 1. 待办主表（业务对象活动快照；细粒度动作流水由事件表承担）
CREATE TABLE IF NOT EXISTS PortalBiz_WorkItems (
    work_item_id        BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '技术主键',
    business_kind       VARCHAR(80)  NOT NULL COMMENT '业务类型键，五值白名单应用层校验',
    business_id         VARCHAR(80)  NOT NULL COMMENT '业务对象标识，非空白由应用层校验',
    title               VARCHAR(200) NOT NULL COMMENT '标题，非空白由应用层校验',
    summary             VARCHAR(500) NULL COMMENT '低敏摘要',
    work_item_status    VARCHAR(20)  NOT NULL DEFAULT 'Open' COMMENT '五值：Open/InProgress/Completed/Cancelled/Expired',
    assigned_user_id    BIGINT(20)   NULL COMMENT '指派用户，指向 sys_user（C-04）；与指派角色至少一项非空',
    assigned_role_key   VARCHAR(120) NULL COMMENT '指派角色键，与指派用户至少一项非空',
    created_utc         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by          VARCHAR(100) NOT NULL COMMENT '创建人，非空白由应用层校验',
    due_utc             DATETIME     NULL COMMENT '到期时间',
    completed_utc       DATETIME     NULL COMMENT '完成时间；终态必填由应用层校验',
    completed_by        VARCHAR(100) NULL COMMENT '完成人；终态必填且非空白由应用层校验',
    row_version         BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    active_business_key VARCHAR(170) GENERATED ALWAYS AS (
        CASE WHEN work_item_status IN ('Open', 'InProgress')
             THEN CONCAT(business_kind, CHAR(31), business_id)
             ELSE NULL END
    ) STORED COMMENT '活动业务对象唯一键；非活动为 NULL，唯一索引允许多个 NULL',
    PRIMARY KEY (work_item_id),
    UNIQUE KEY uq_work_items_active_business (active_business_key),
    KEY ix_work_items_status_created (work_item_status, created_utc, work_item_id),
    KEY ix_work_items_assigned_user_status (assigned_user_id, work_item_status, created_utc),
    KEY ix_work_items_assigned_role_status (assigned_role_key, work_item_status, created_utc),
    CONSTRAINT fk_work_items_assigned_user FOREIGN KEY (assigned_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办投影；活动业务对象唯一由生成列唯一键强制';

-- 2. 待办事件表（迁移必写；不建第二套审计链）
CREATE TABLE IF NOT EXISTS PortalBiz_WorkItemEvents (
    event_id       BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '事件主键，稳定时序',
    work_item_id   BIGINT(20)   NOT NULL COMMENT '所属待办，指向 PortalBiz_WorkItems，删除级联',
    occurred_utc   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
    event_type     VARCHAR(40)  NOT NULL COMMENT '八值：Created/Claimed/Approved/Rejected/Cancelled/Commented/Completed/Reopened',
    actor_user_id  BIGINT(20)   NULL COMMENT '操作者，指向 sys_user（C-04）；空值不是真实身份，审计不得解读为系统动作',
    actor_name     VARCHAR(100) NOT NULL COMMENT '操作者展示名，非空白由应用层校验',
    from_status    VARCHAR(20)  NULL COMMENT '前状态，五值白名单应用层校验',
    to_status      VARCHAR(20)  NULL COMMENT '后状态，五值白名单应用层校验',
    comment        VARCHAR(1000) NULL COMMENT '意见，可空但非空白',
    row_version    BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (event_id),
    KEY ix_work_item_events_item_utc (work_item_id, occurred_utc, event_id),
    CONSTRAINT fk_work_item_events_items FOREIGN KEY (work_item_id) REFERENCES PortalBiz_WorkItems(work_item_id) ON DELETE CASCADE,
    CONSTRAINT fk_work_item_events_actor_user FOREIGN KEY (actor_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办事件；迁移必写，审计走 V5';
