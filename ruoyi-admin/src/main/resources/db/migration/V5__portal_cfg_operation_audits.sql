-- V5: 统一运营审计表（W-hry-P11）
-- 来源：HIA-ASPNETPortal src/Setup/PortalCfg_OperationAudits.sql，按 MySQL 5.7 与 W-hry-P7 裁定转换。
-- 转换原则：独立统一审计表，按 CorrelationId 与若依日志关联，不改 sys_*（A-01）；
--   SQL Server 类型转 MySQL 5.7；CHECK 不写（5.7 忽略，Outcome 三值由应用层校验）；
--   索引 DESC 在 MySQL 5.7 不产生降序存储，按普通索引落地，降序由应用层 ORDER BY 保证；
--   只建空表，不复制样例审计数据、凭据、Token 或请求正文。

CREATE TABLE IF NOT EXISTS PortalCfg_OperationAudits (
    audit_id         BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '自增主键，稳定排序补充键',
    occurred_utc     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间（服务端时区）',
    category         VARCHAR(80)  NOT NULL COMMENT '类别，调用方净化',
    action           VARCHAR(80)  NOT NULL COMMENT '动作，调用方净化',
    outcome          VARCHAR(20)  NOT NULL DEFAULT 'Success' COMMENT '三值：Success/Failure/Skipped，白名单由应用层校验',
    actor_user_name  VARCHAR(100) NOT NULL COMMENT '操作者用户名，低敏展示字段',
    target_type      VARCHAR(80)  NOT NULL COMMENT '目标类型',
    target_id        VARCHAR(200) NOT NULL COMMENT '目标标识，不存正文',
    summary          VARCHAR(500) NOT NULL COMMENT '低敏摘要，调用方必须截断',
    related_event_id VARCHAR(64)  NULL COMMENT '关联事件编号',
    client_ip        VARCHAR(64)  NULL COMMENT '低敏来源 IP',
    user_agent       VARCHAR(400) NULL COMMENT '低敏 UA 摘要',
    correlation_id   VARCHAR(64)  NULL COMMENT '与若依日志及跨域链路关联',
    PRIMARY KEY (audit_id),
    KEY ix_operation_audits_occurred (occurred_utc, audit_id),
    KEY ix_operation_audits_category_action (category, action, occurred_utc),
    KEY ix_operation_audits_target (target_type, target_id, occurred_utc)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一运营审计；只存低敏摘要，保留策略在线180天+归档730天，禁止删除';
