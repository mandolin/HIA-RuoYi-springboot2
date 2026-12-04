package com.ruoyi.portal.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <lang>
 *   <zh-CN>模块清单服务端契约。声明模块身份、能力与入口，不产生授权；resources 以不可变副本保存。</zh-CN>
 *   <en>Server-side contract for a module manifest. Declares identity, capability and entry without granting permission; resources are held as an immutable copy.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalModuleManifest
{
    private final int schemaVersion;
    private final String packageId;
    private final String displayName;
    private final String version;
    private final String minimumPortalVersion;
    private final String desktopEntry;
    private final List<String> resources;
    private final String capability;
    private final String moduleKind;

    public PortalModuleManifest(int schemaVersion, String packageId, String displayName, String version,
            String minimumPortalVersion, String desktopEntry, List<String> resources, String capability,
            String moduleKind)
    {
        this.schemaVersion = schemaVersion;
        this.packageId = packageId;
        this.displayName = displayName;
        this.version = version;
        this.minimumPortalVersion = minimumPortalVersion;
        this.desktopEntry = desktopEntry;
        this.resources = resources == null ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<String>(resources));
        this.capability = capability;
        this.moduleKind = moduleKind;
    }

    public int getSchemaVersion()
    {
        return schemaVersion;
    }

    public String getPackageId()
    {
        return packageId;
    }

    public String getDisplayName()
    {
        return displayName;
    }

    public String getVersion()
    {
        return version;
    }

    public String getMinimumPortalVersion()
    {
        return minimumPortalVersion;
    }

    public String getDesktopEntry()
    {
        return desktopEntry;
    }

    public List<String> getResources()
    {
        return resources;
    }

    public String getCapability()
    {
        return capability;
    }

    public String getModuleKind()
    {
        return moduleKind;
    }
}
