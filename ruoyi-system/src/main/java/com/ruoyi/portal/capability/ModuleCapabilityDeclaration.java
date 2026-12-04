package com.ruoyi.portal.capability;

/**
 * <lang>
 *   <zh-CN>模块能力声明。packageId 标识谁提供，capabilityId 标识服务哪个能力；声明不产生授权。</zh-CN>
 *   <en>Module capability declaration. packageId identifies the provider, capabilityId identifies the served capability; a declaration grants no permission.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class ModuleCapabilityDeclaration
{
    private final String packageId;
    private final String capabilityId;
    private final String moduleKind;

    public ModuleCapabilityDeclaration(String packageId, String capabilityId, String moduleKind)
    {
        this.packageId = packageId;
        this.capabilityId = capabilityId;
        this.moduleKind = moduleKind;
    }

    public String getPackageId()
    {
        return packageId;
    }

    public String getCapabilityId()
    {
        return capabilityId;
    }

    public String getModuleKind()
    {
        return moduleKind;
    }
}
