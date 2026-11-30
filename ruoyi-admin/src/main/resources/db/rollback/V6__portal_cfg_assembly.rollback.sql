-- V6 回滚补偿脚本（W-hry-P12）
-- Flyway 社区版无 undo；本脚本放在 db/rollback/，不被 Flyway 自动扫描。
-- 回滚 = 手动执行本脚本 + 迁移前快照（快照不入库）。
-- 执行顺序按依赖反向：先子表后父表，与安装顺序对称。
-- 注意：SystemSettingAudits 为独立审计表，按 V5 口径不在运行期随意删除；
--   本脚本只用于迁移撤销，执行前须确认审计数据已归档并获维护者授权。

DROP TABLE IF EXISTS PortalCfg_UserRegistrations;
DROP TABLE IF EXISTS PortalCfg_RegistrationInvites;
DROP TABLE IF EXISTS PortalCfg_SystemSettingAudits;
DROP TABLE IF EXISTS PortalCfg_SystemSettings;
DROP TABLE IF EXISTS PortalCfg_TabThemeOverrides;
DROP TABLE IF EXISTS PortalCfg_ModulePackageStates;
DROP TABLE IF EXISTS PortalCfg_ModuleSettings;
DROP TABLE IF EXISTS PortalCfg_Modules;
DROP TABLE IF EXISTS PortalCfg_ModuleDefinitions;
DROP TABLE IF EXISTS PortalCfg_Tabs;
DROP TABLE IF EXISTS PortalCfg_Globals;
