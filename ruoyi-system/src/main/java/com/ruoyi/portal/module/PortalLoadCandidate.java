package com.ruoyi.portal.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <lang>
 *   <zh-CN>装载候选：模块清单、依赖包标识与包状态；依赖只表达装载顺序，不产生授权。</zh-CN>
 *   <en>Load candidate: a module manifest, dependency package IDs and package state; dependencies express order only and grant no permission.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalLoadCandidate
{
    public static final String PACKAGE_ENABLED = "Enabled";
    public static final String PACKAGE_DISABLED = "Disabled";

    private final PortalModuleManifest manifest;
    private final List<String> dependencies;
    private final String packageState;

    public PortalLoadCandidate(PortalModuleManifest manifest, List<String> dependencies, String packageState)
    {
        this.manifest = manifest;
        this.dependencies = dependencies == null ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<String>(dependencies));
        this.packageState = packageState;
    }

    public PortalModuleManifest getManifest()
    {
        return manifest;
    }

    public List<String> getDependencies()
    {
        return dependencies;
    }

    public String getPackageState()
    {
        return packageState;
    }
}
