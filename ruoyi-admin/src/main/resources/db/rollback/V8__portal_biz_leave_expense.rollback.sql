-- V8 回滚补偿脚本（W-hry-P14）
-- Flyway 社区版无 undo；本脚本放在 db/rollback/，不被 Flyway 自动扫描。
-- 回滚 = 手动执行本脚本 + 迁移前快照（快照不入库）。
-- 两表无相互依赖，按稳定顺序删除，与安装顺序对称。

DROP TABLE IF EXISTS PortalBiz_ExpenseReimbursements;
DROP TABLE IF EXISTS PortalBiz_LeaveRequests;
