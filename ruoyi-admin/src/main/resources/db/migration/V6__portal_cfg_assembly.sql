-- V6: 门户装配与配置（W-hry-P12）
-- 来源：HIA-ASPNETPortal src/Setup 六份源 SQL，按 MySQL 5.7 与 W-hry-P7 裁定转换。
-- 转换原则：不动若依 sys_*；C-01 Tabs 与 sys_menu 并存、C-03 SystemSettings 与 sys_config 并存；
--   C-04 旧账号三表不照搬，UserRegistrations.user_id 改指 sys_user；
--   SQL Server 类型转 MySQL 5.7；CHECK 不写（5.7 忽略，规则留应用层）；
--   只建结构，不复制种子配置、导航样例、邀请码、注册记录或凭据；装载运行链留 C-hry-P4。

-- 1. 门户根
CREATE TABLE IF NOT EXISTS PortalCfg_Globals (
    portal_id              BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '门户根主键',
    portal_name            VARCHAR(150) NOT NULL COMMENT '门户名',
    always_show_edit_button TINYINT(1)  NULL DEFAULT 0 COMMENT '是否始终显示编辑按钮',
    PRIMARY KEY (portal_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门户根配置';

-- 2. 页签/导航（含多语言列，源 PortalCfg_TabModuleMultilingualNames.sql 为加列脚本）
CREATE TABLE IF NOT EXISTS PortalCfg_Tabs (
    tab_id                     BIGINT(20)  NOT NULL AUTO_INCREMENT COMMENT '页签主键',
    tab_name                   VARCHAR(150) NOT NULL COMMENT '页签名（中文回退值）',
    tab_order                  INT         NULL DEFAULT 0 COMMENT '排序',
    access_roles               VARCHAR(250) NULL COMMENT '访问角色',
    show_mobile                TINYINT(1)  NULL DEFAULT 0 COMMENT '是否显示于移动端',
    mobile_tab_name            VARCHAR(150) NULL COMMENT '移动端页签名',
    portal_id                  BIGINT(20)  NULL COMMENT '所属门户根',
    tab_name_en                VARCHAR(150) NULL COMMENT '英文名',
    tab_name_localized_json    TEXT        NULL COMMENT '其它语言 JSON，合法性由应用层校验',
    mobile_tab_name_en         VARCHAR(150) NULL COMMENT '移动端英文名',
    mobile_tab_name_localized_json TEXT    NULL COMMENT '移动端其它语言 JSON',
    navigation_key             VARCHAR(150) NULL COMMENT '导航稳定键，门控键与显示名解耦',
    PRIMARY KEY (tab_id),
    KEY ix_tabs_portal (portal_id),
    CONSTRAINT fk_tabs_globals FOREIGN KEY (portal_id) REFERENCES PortalCfg_Globals(portal_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='页签与导航；不建与 sys_menu 的关系（C-01）';

-- 3. 模块类型定义
CREATE TABLE IF NOT EXISTS PortalCfg_ModuleDefinitions (
    module_def_id       BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '模块定义主键',
    friendly_name       VARCHAR(150) NOT NULL COMMENT '友好名',
    desktop_source_file VARCHAR(250) NOT NULL COMMENT '桌面入口源文件',
    mobile_source_file  VARCHAR(250) NULL COMMENT '移动入口源文件',
    PRIMARY KEY (module_def_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模块类型定义；不复制样例定义';

-- 4. 模块实例（含多语言列；同一页签同一模块定义唯一升为数据库唯一键）
CREATE TABLE IF NOT EXISTS PortalCfg_Modules (
    module_id                  BIGINT(20)  NOT NULL AUTO_INCREMENT COMMENT '模块实例主键',
    module_title               VARCHAR(150) NOT NULL COMMENT '模块标题（中文回退值）',
    module_order               INT         NULL COMMENT '排序',
    edit_roles                 VARCHAR(250) NULL COMMENT '编辑角色，内容约定不等于管理员权限',
    pane_name                  VARCHAR(50)  NOT NULL COMMENT '窗格名',
    show_mobile                TINYINT(1)  NULL DEFAULT 0 COMMENT '是否显示于移动端',
    cache_timeout              INT         NULL DEFAULT 0 COMMENT '缓存超时',
    module_def_id              BIGINT(20)  NULL COMMENT '模块定义 ID；源无外键，不新增',
    tab_id                     BIGINT(20)  NULL COMMENT '所属页签',
    module_title_en            VARCHAR(150) NULL COMMENT '英文标题',
    module_title_localized_json TEXT        NULL COMMENT '其它语言 JSON，合法性由应用层校验',
    PRIMARY KEY (module_id),
    UNIQUE KEY uq_modules_tab_def (tab_id, module_def_id),
    KEY ix_modules_def (module_def_id),
    CONSTRAINT fk_modules_tabs FOREIGN KEY (tab_id) REFERENCES PortalCfg_Tabs(tab_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模块实例；同一页签同一模块定义唯一';

-- 5. 模块级键值设置
CREATE TABLE IF NOT EXISTS PortalCfg_ModuleSettings (
    module_setting_id BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '设置主键',
    setting_name      VARCHAR(50)  NOT NULL COMMENT '设置名',
    setting_text      VARCHAR(250) NULL COMMENT '设置值（低敏）',
    module_id         BIGINT(20)   NULL COMMENT '所属模块实例',
    PRIMARY KEY (module_setting_id),
    KEY ix_module_settings_module (module_id),
    CONSTRAINT fk_module_settings_modules FOREIGN KEY (module_id) REFERENCES PortalCfg_Modules(module_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模块级键值设置';

-- 6. 包启停状态（无状态行按启用处理，运行期语义留 C-hry-P4）
CREATE TABLE IF NOT EXISTS PortalCfg_ModulePackageStates (
    package_id   VARCHAR(100) NOT NULL COMMENT '稳定包 ID，唯一业务键',
    is_enabled   TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用',
    note         VARCHAR(500) NULL COMMENT '低敏维护备注，不存包内容',
    updated_by   VARCHAR(100) NOT NULL DEFAULT 'system' COMMENT '更新人',
    updated_utc  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    row_version  BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (package_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部署包启停状态；不承载包定义或内容';

-- 7. 页签主题覆盖（源注释明确不建外键，只存已部署主题包名）
CREATE TABLE IF NOT EXISTS PortalCfg_TabThemeOverrides (
    tab_id      BIGINT(20)   NOT NULL COMMENT '页签 ID，一页签一覆盖',
    theme_name  VARCHAR(64)  NOT NULL COMMENT '已部署主题包名，不存 CSS/JS/ZIP/URL',
    updated_by  VARCHAR(100) NULL COMMENT '更新人',
    updated_utc DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    row_version BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (tab_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='页签主题覆盖；无外键，运行时校验 Tab 与主题包';

-- 8. 系统设置（数据库覆盖层，不取代外置凭据源）
CREATE TABLE IF NOT EXISTS PortalCfg_SystemSettings (
    setting_key   VARCHAR(200) NOT NULL COMMENT '设置键',
    setting_value TEXT         NULL COMMENT '低敏设置值，敏感配置由应用层拦截',
    value_type    VARCHAR(50)  NOT NULL COMMENT '六值白名单：Boolean/Integer/String/Enum/Path/Duration',
    source_level  VARCHAR(50)  NOT NULL DEFAULT 'Database' COMMENT '来源级别，固定 Database',
    can_delete    TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否可删',
    updated_by    VARCHAR(100) NULL COMMENT '更新人',
    updated_utc   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    row_version   BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运行设置的数据库覆盖层；与 sys_config 并存（C-03）';

-- 9. 系统设置变更审计（独立，不随设置级联删除）
CREATE TABLE IF NOT EXISTS PortalCfg_SystemSettingAudits (
    audit_id       BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '审计主键',
    setting_key    VARCHAR(200) NOT NULL COMMENT '设置键',
    change_type    VARCHAR(20)  NOT NULL COMMENT 'Insert/Update/Delete 白名单',
    old_value      TEXT         NULL COMMENT '低敏旧值摘要',
    new_value      TEXT         NULL COMMENT '低敏新值摘要',
    changed_by     VARCHAR(100) NOT NULL COMMENT '变更人',
    changed_utc    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
    change_reason  VARCHAR(500) NULL COMMENT '变更原因',
    client_ip      VARCHAR(64)  NULL COMMENT '低敏来源 IP',
    user_agent     VARCHAR(400) NULL COMMENT '低敏 UA 摘要',
    correlation_id VARCHAR(64)  NULL COMMENT '关联编号',
    PRIMARY KEY (audit_id),
    KEY ix_setting_audits_key (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统设置变更审计；只存低敏摘要';

-- 10. 邀请码
CREATE TABLE IF NOT EXISTS PortalCfg_RegistrationInvites (
    invite_code           VARCHAR(64)  NOT NULL COMMENT '邀请码主键',
    description           VARCHAR(200) NULL COMMENT '说明',
    expires_utc           DATETIME     NOT NULL COMMENT '过期时间',
    max_uses              INT          NULL COMMENT '最大使用次数，NULL 不限次',
    used_count            INT          NOT NULL DEFAULT 0 COMMENT '已用次数，非负由应用层校验',
    is_enabled            TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用',
    require_employee_code TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否需要工号',
    created_by            VARCHAR(100) NULL COMMENT '创建人',
    created_utc           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    row_version           BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (invite_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邀请码；不复制样例邀请';

-- 11. 注册审核（源外键 Portal_Users 改指若依 sys_user，C-04）
CREATE TABLE IF NOT EXISTS PortalCfg_UserRegistrations (
    registration_id  BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '注册审核主键',
    user_id          BIGINT(20)   NOT NULL COMMENT '若依 sys_user.user_id，一用户一审核行',
    status           VARCHAR(30)  NOT NULL COMMENT 'Approved/PendingApproval/Rejected 白名单',
    requires_approval TINYINT(1)  NOT NULL DEFAULT 1 COMMENT '是否需审批',
    employee_code    VARCHAR(100) NULL COMMENT '工号（低敏）',
    invite_code      VARCHAR(64)  NULL COMMENT '来源邀请码',
    registered_utc   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    approved_utc     DATETIME     NULL COMMENT '通过时间',
    approved_by      VARCHAR(100) NULL COMMENT '通过人',
    rejected_utc     DATETIME     NULL COMMENT '拒绝时间',
    rejected_by      VARCHAR(100) NULL COMMENT '拒绝人',
    review_note      VARCHAR(500) NULL COMMENT '审核意见',
    row_version      BIGINT(20)   NOT NULL DEFAULT 0 COMMENT '版本号',
    PRIMARY KEY (registration_id),
    UNIQUE KEY uq_user_registrations_user (user_id),
    KEY ix_user_registrations_invite (invite_code),
    CONSTRAINT fk_user_registrations_sys_user FOREIGN KEY (user_id) REFERENCES sys_user(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_user_registrations_invite FOREIGN KEY (invite_code) REFERENCES PortalCfg_RegistrationInvites(invite_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='注册审核元数据；外键改指 sys_user，不改若依表';
