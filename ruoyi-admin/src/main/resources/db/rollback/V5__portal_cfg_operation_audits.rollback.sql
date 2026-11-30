-- V5 回滚补偿脚本（W-hry-P11）
-- Flyway 社区版无 undo；本脚本放在 db/rollback/，不被 Flyway 自动扫描。
-- 回滚 = 手动执行本脚本 + 迁移前快照（快照不入库）。
-- 注意：运行期禁止删除审计记录；本脚本只用于迁移撤销。
-- 执行前须确认审计数据已按保留策略归档，并获得维护者明确授权。

DROP TABLE IF EXISTS PortalCfg_OperationAudits;
