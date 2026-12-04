-- V11 回滚补偿脚本（W-hry-P23）
-- Flyway 社区版无 undo；本脚本放在 db/rollback/，不被 Flyway 自动扫描。
-- 回滚 = 手动执行本脚本 + 迁移前快照（快照不入库）。
-- 执行顺序按依赖反向：先删索引后删列，与安装顺序对称。
-- 注意：本脚本只回退结构，不删除任何业务数据；执行前须确认无安装实例引用这些列。

DROP INDEX ix_modules_install_package ON PortalCfg_Modules;
DROP INDEX ix_module_defs_owner_package ON PortalCfg_ModuleDefinitions;

ALTER TABLE PortalCfg_Modules DROP COLUMN install_package_id;
ALTER TABLE PortalCfg_ModuleDefinitions DROP COLUMN owner_package_id;
