-- V9 回滚补偿脚本（W-hry-P15）
-- Flyway 社区版无 undo；本脚本放在 db/rollback/，不被 Flyway 自动扫描。
-- 回滚 = 手动执行本脚本 + 迁移前快照（快照不入库）。
-- 三表有依赖：事件表与参与人表引用事项表，事项表自引用父项，按依赖反向删除。

DROP TABLE IF EXISTS PortalBiz_CollaborationItemParticipants;
DROP TABLE IF EXISTS PortalBiz_CollaborationItemEvents;
DROP TABLE IF EXISTS PortalBiz_CollaborationItems;
