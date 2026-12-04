-- V11: 模块安装卸载的引用追溯列（W-hry-P23）
-- 来源：Portal照搬清单第 5.1 节"安装写四表，卸载反向清实例、回收无引用定义、删包状态、移除空页签"；
--   V6 四表装配链（PortalCfg_Globals → Tabs → ModuleDefinitions → Modules）。
-- 转换原则：四表已由 V6 建立，不重复建表；只补安装来源追溯列，使卸载可判定引用来源；
--   不动若依 sys_*；CHECK 不写（MySQL 5.7 忽略，规则留应用层）；
--   不写外键到 PortalCfg_ModulePackageStates（源规格无此外键）；不复制种子数据。

-- 1. 模块实例追溯安装来源包
ALTER TABLE PortalCfg_Modules
    ADD COLUMN install_package_id VARCHAR(100) NULL COMMENT '安装该模块实例的包标识，供卸载判定引用来源';

CREATE INDEX ix_modules_install_package ON PortalCfg_Modules (install_package_id);

-- 2. 模块定义追溯归属包，供回收无引用定义时判定
ALTER TABLE PortalCfg_ModuleDefinitions
    ADD COLUMN owner_package_id VARCHAR(100) NULL COMMENT '定义归属包标识，供卸载回收判引用';

CREATE INDEX ix_module_defs_owner_package ON PortalCfg_ModuleDefinitions (owner_package_id);
