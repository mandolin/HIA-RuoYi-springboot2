package com.ruoyi.portal.capability;

/**
 * <lang>
 *   <zh-CN>能力词表条目。层是分类不是等级，层间不蕴含；主责模块与权限键前缀只作关系说明。</zh-CN>
 *   <en>Capability vocabulary entry. A layer is a classification, not a maturity level; primary module and permission prefix are descriptive only.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalCapabilityDefinition
{
    private final String capabilityId;
    private final String layer;
    private final String status;
    private final String primaryModuleId;
    private final String permissionKeyPrefix;

    public PortalCapabilityDefinition(String capabilityId, String layer, String status,
            String primaryModuleId, String permissionKeyPrefix)
    {
        this.capabilityId = capabilityId;
        this.layer = layer;
        this.status = status;
        this.primaryModuleId = primaryModuleId;
        this.permissionKeyPrefix = permissionKeyPrefix == null ? "" : permissionKeyPrefix;
    }

    public String getCapabilityId()
    {
        return capabilityId;
    }

    public String getLayer()
    {
        return layer;
    }

    public String getStatus()
    {
        return status;
    }

    public String getPrimaryModuleId()
    {
        return primaryModuleId;
    }

    public String getPermissionKeyPrefix()
    {
        return permissionKeyPrefix;
    }
}
