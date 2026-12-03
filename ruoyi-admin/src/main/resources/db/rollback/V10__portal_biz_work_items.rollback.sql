-- V10 回滚补偿脚本（W-hry-P16）
-- Flyway 社区版无 undo；本脚本放在 db/rollback/，不被 Flyway 自动扫描。
-- 回滚 = 手动执行本脚本 + 迁移前快照（快照不入库）。
-- 两表有依赖：事件表引用待办主表，按依赖反向删除。

DROP TABLE IF EXISTS PortalBiz_WorkItemEvents;
DROP TABLE IF EXISTS PortalBiz_WorkItems;
