-- V7 回滚补偿脚本（W-hry-P13）
-- Flyway 社区版无 undo；本脚本放在 db/rollback/，不被 Flyway 自动扫描。
-- 回滚 = 手动执行本脚本 + 迁移前快照（快照不入库）。
-- 执行顺序按依赖反向：先事件表后申请表，与安装顺序对称。

DROP TABLE IF EXISTS PortalBiz_WorkflowEvents;
DROP TABLE IF EXISTS PortalBiz_BusinessApplications;
