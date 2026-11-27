-- 回滚脚本：V3__portal_identity_org.sql 的补偿迁移
-- 机制：Flyway 社区版无 undo；回滚 = 手动执行本脚本 + 迁移前快照恢复（快照不入库）。
-- 存放于 db/rollback/，不被 Flyway 自动扫描。
-- 执行前须确认：无业务依赖这些表；已备份当前库；维护者明确指令。

DROP TABLE IF EXISTS Portal_UserSecurityStates;
DROP TABLE IF EXISTS Portal_UserCredentials;
DROP TABLE IF EXISTS PortalBiz_OrganizationUnits;
DROP TABLE IF EXISTS PortalBiz_UserProfiles;
