package com.ruoyi.portal.module;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * <lang>
 *   <zh-CN>Profile 允许集：默认关闭、显式开启；* 只覆盖 Core，Independent 必须在每个活动档位显式列出；notMounted 不视为放行。</zh-CN>
 *   <en>Profile allowlist: closed by default and opened explicitly; * covers Core only, Independent must be listed in every active profile; notMounted never grants mounting.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalProfileAllowlist
{
    public static final String WILDCARD = "*";
    public static final String NOT_MOUNTED = "notMounted";

    private final Map<String, Set<String>> allowedByProfile;

    public PortalProfileAllowlist(Map<String, Set<String>> allowedByProfile)
    {
        this.allowedByProfile = allowedByProfile;
    }

    /**
     * <lang>
     *   <zh-CN>包在指定档位是否放行；未登记档位或包不在集合内一律关闭。notMounted 登记存在也不放行。</zh-CN>
     *   <en>Whether a package is allowed in a profile; unknown profiles or unlisted packages stay closed, and notMounted never opens.</en>
     * </lang>
     *
     * @param profile 活动档位
     * @param packageId 模块包标识
     * @param moduleKind 模块类型（Core/Independent）
     * @return 是否放行
     */
    public boolean isAllowed(String profile, String packageId, String moduleKind)
    {
        if (profile == null || profile.trim().isEmpty() || packageId == null || packageId.trim().isEmpty())
        {
            return false;
        }
        Set<String> allowed = allowedByProfile == null ? null : allowedByProfile.get(profile);
        if (allowed == null || allowed.isEmpty())
        {
            return false;
        }
        boolean independent = PortalModuleManifestValidator.MODULE_KIND_INDEPENDENT.equals(moduleKind);
        if (allowed.contains(NOT_MOUNTED))
        {
            return false;
        }
        if (allowed.contains(packageId))
        {
            return true;
        }
        return !independent && allowed.contains(WILDCARD);
    }

    /**
     * <lang>
     *   <zh-CN>构造只放行指定档位与包集合的允许集；输入集合复制为不可变集合。</zh-CN>
     *   <en>Builds an allowlist for the given profiles and packages; input sets are copied as immutable sets.</en>
     * </lang>
     *
     * @param profile 档位
     * @param packages 包名集合
     * @return 允许集
     */
    public static PortalProfileAllowlist of(String profile, String... packages)
    {
        java.util.HashMap<String, Set<String>> map = new java.util.HashMap<String, Set<String>>();
        Set<String> values = packages == null ? Collections.<String>emptySet()
                : Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(packages)));
        map.put(profile, values);
        return new PortalProfileAllowlist(Collections.unmodifiableMap(map));
    }
}
