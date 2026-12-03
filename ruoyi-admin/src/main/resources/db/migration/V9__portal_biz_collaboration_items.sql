-- V9: 协同事项主表、协同事项事件表与参与人表（W-hry-P15）
-- 来源：HIA-ASPNETPortal src/Setup/PortalBiz_CollaborationItems.sql、PortalBiz_CollaborationItemEvents.sql、
--   PortalBiz_CollaborationItemParticipants.sql、PortalBiz_CollaborationItemCommentWorkflow.sql（P23.6 事件形态），
--   按 MySQL 5.7 与 C-04 转换。
-- 转换原则：发起人/负责人/最近办理人/操作者/参与人外键由旧 Portal_Users 改指若依 sys_user；员工与组织外键指向 V4/V3；
--   SQL Server 类型转 MySQL 5.7；CHECK 不写（5.7 忽略，状态/动作/意见必填/父子终态规则留应用层）；
--   只建结构，不复制样例事项、事件与参与人数据；状态机守卫与事件写入由 Java 应用层实现。
-- 差异：源三个 WHERE ... IS NOT NULL 过滤索引在 5.7 无等价部分索引，改用前导列相同的普通复合索引。

-- 1. 协同事项主表（当前事实快照；细粒度动作流水由事件表承担）
CREATE TABLE IF NOT EXISTS PortalBiz_CollaborationItems (
    item_id               BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '技术主键',
    item_code             VARCHAR(40)  NOT NULL COMMENT '业务稳定键，唯一',
    item_type_key         VARCHAR(80)  NOT NULL COMMENT '事项类型键，非空白由应用层校验',
    title                 VARCHAR(200) NOT NULL COMMENT '标题，非空白由应用层校验',
    summary               VARCHAR(500) NULL COMMENT '低敏摘要',
    description           TEXT         NULL COMMENT '低敏正文，不存附件/凭据',
    item_status           VARCHAR(20)  NOT NULL DEFAULT 'Submitted' COMMENT '八值：Draft/Submitted/InProgress/Returned/Completed/Rejected/Cancelled/Closed',
    initiator_user_id     BIGINT(20)   NOT NULL COMMENT '发起人，指向 sys_user（C-04）',
    initiator_employee_id BIGINT(20)   NULL COMMENT '发起员工，指向 V4',
    owner_user_id         BIGINT(20)   NULL COMMENT '负责人，指向 sys_user（C-04）；与负责人角色二选一或并存',
    owner_role_key        VARCHAR(120) NULL COMMENT '负责人角色键，可空但非空白',
    organization_unit_id  BIGINT(20)   NULL COMMENT '组织单元，指向 V3',
    priority_key          VARCHAR(20)  NULL COMMENT '优先级：Normal/Important',
    due_utc               DATETIME     NULL COMMENT '期限',
    submitted_utc         DATETIME     NULL COMMENT '提交时间',
    completed_utc         DATETIME     NULL COMMENT '完成时间；终态必填由应用层校验',
    closed_utc            DATETIME     NULL COMMENT '关闭时间；仅 Closed 状态由应用层校验',
    last_action_utc       DATETIME     NULL COMMENT '最近办理时间',
    last_action_by_user_id BIGINT(20)  NULL COMMENT '最近办理人，指向 sys_user（C-04）',
    last_action_comment   VARCHAR(1000) NULL COMMENT '最近办理意见，低敏',
    created_utc           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by            VARCHAR(100) NOT NULL COMMENT '创建人，非空白由应用层校验',
    updated_utc           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    updated_by            VARCHAR(100) NOT NULL COMMENT '更新人，非空白由应用层校验',
    row_version           BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    parent_item_id        BIGINT(20)   NULL COMMENT '父项，自引用；顶层为空，不自环由应用层校验',
    PRIMARY KEY (item_id),
    UNIQUE KEY uq_collaboration_items_code (item_code),
    KEY ix_collaboration_items_status_action (item_status, last_action_utc, item_id),
    KEY ix_collaboration_items_initiator (initiator_user_id, last_action_utc, item_id),
    KEY ix_collaboration_items_owner_user_status (owner_user_id, item_status, last_action_utc),
    KEY ix_collaboration_items_owner_role_status (owner_role_key, item_status, last_action_utc),
    KEY ix_collaboration_items_parent (parent_item_id, item_status, last_action_utc),
    CONSTRAINT fk_collaboration_items_initiator_user FOREIGN KEY (initiator_user_id) REFERENCES sys_user(user_id),
    CONSTRAINT fk_collaboration_items_owner_user FOREIGN KEY (owner_user_id) REFERENCES sys_user(user_id),
    CONSTRAINT fk_collaboration_items_last_action_user FOREIGN KEY (last_action_by_user_id) REFERENCES sys_user(user_id),
    CONSTRAINT fk_collaboration_items_employee FOREIGN KEY (initiator_employee_id) REFERENCES PortalBiz_Employees(employee_id),
    CONSTRAINT fk_collaboration_items_org FOREIGN KEY (organization_unit_id) REFERENCES PortalBiz_OrganizationUnits(organization_unit_id),
    CONSTRAINT fk_collaboration_items_parent FOREIGN KEY (parent_item_id) REFERENCES PortalBiz_CollaborationItems(item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同事项主表；八状态十五迁移守卫由应用层实现';

-- 2. 协同事项事件表（迁移必写；含 P23.6 事件类型与可见范围）
CREATE TABLE IF NOT EXISTS PortalBiz_CollaborationItemEvents (
    event_id         BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '事件主键，稳定时序',
    item_id          BIGINT(20)   NOT NULL COMMENT '所属事项，指向 PortalBiz_CollaborationItems，删除级联',
    occurred_utc     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
    event_type       VARCHAR(30)  NOT NULL DEFAULT 'WorkflowAction' COMMENT '事件类型：WorkflowAction/Comment',
    action_key       VARCHAR(40)  NULL COMMENT '动作键九值；评论事件为空',
    visibility_scope VARCHAR(30)  NOT NULL DEFAULT 'ItemParticipants' COMMENT '可见范围：ItemParticipants/Administrators',
    actor_user_id    BIGINT(20)   NULL COMMENT '操作者，指向 sys_user；空值表示系统动作',
    actor_name       VARCHAR(100) NOT NULL COMMENT '操作者展示名，非空白由应用层校验',
    from_status      VARCHAR(20)  NULL COMMENT '前状态，八值白名单应用层校验',
    to_status        VARCHAR(20)  NULL COMMENT '后状态，八值白名单应用层校验',
    comment          VARCHAR(1000) NULL COMMENT '意见；Return/Reject 必填由应用层校验',
    event_data_json  TEXT         NULL COMMENT '低敏事件摘要 JSON，合法性由应用层校验',
    row_version      BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (event_id),
    KEY ix_collaboration_item_events_item_utc (item_id, occurred_utc, event_id),
    KEY ix_collaboration_item_events_item_visibility_utc (item_id, visibility_scope, occurred_utc, event_id),
    CONSTRAINT fk_collaboration_item_events_items FOREIGN KEY (item_id) REFERENCES PortalBiz_CollaborationItems(item_id) ON DELETE CASCADE,
    CONSTRAINT fk_collaboration_item_events_actor_user FOREIGN KEY (actor_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同事项事件；迁移必写，可见范围由应用层投影，不建第二套审计链';

-- 3. 协同事项参与人表（集合扩展维度，不是授权真源）
CREATE TABLE IF NOT EXISTS PortalBiz_CollaborationItemParticipants (
    participant_id       BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '技术主键',
    item_id              BIGINT(20)   NOT NULL COMMENT '所属事项，指向 PortalBiz_CollaborationItems，删除级联',
    user_id              BIGINT(20)   NOT NULL COMMENT '参与人，指向 sys_user（C-04）',
    participant_role_key VARCHAR(20)  NOT NULL COMMENT '参与角色：Collaborator/Watcher',
    created_utc          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    created_by           VARCHAR(100) NOT NULL COMMENT '创建人，非空白由应用层校验',
    row_version          BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (participant_id),
    UNIQUE KEY uq_collaboration_item_participants_item_user (item_id, user_id),
    KEY ix_collaboration_item_participants_user (user_id, item_id),
    CONSTRAINT fk_collaboration_item_participants_items FOREIGN KEY (item_id) REFERENCES PortalBiz_CollaborationItems(item_id) ON DELETE CASCADE,
    CONSTRAINT fk_collaboration_item_participants_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='协同事项参与人；协办与关注，不承担授权职责';
