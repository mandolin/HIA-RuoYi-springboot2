-- 回滚脚本：V4__portal_employee_bindings.sql 的补偿迁移
-- 机制：Flyway 社区版无 undo；回滚 = 手动执行本脚本 + 迁移前快照恢复（快照不入库）。
-- 存放于 db/rollback/，不被 Flyway 自动扫描。
-- 执行前须确认：无业务依赖这些表；已备份当前库；维护者明确指令。
-- 注意：先删有外键依赖的表，再删被依赖的表。

DROP TABLE IF EXISTS PortalBiz_EmployeeProfileCorrectionRequests;
DROP TABLE IF EXISTS PortalBiz_EmployeeProfileConfirmations;
DROP TABLE IF EXISTS PortalBiz_UserEmployeeBindings;
DROP TABLE IF EXISTS PortalBiz_Employees;
DROP TABLE IF EXISTS PortalBiz_ReferenceData;
