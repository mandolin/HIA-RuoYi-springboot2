package com.ruoyi.portal.module;

import com.ruoyi.portal.capability.PortalCapabilityRegistry;
import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>入口真源服务端契约：入口只由 manifest 的 desktopEntry 派生，且须清单合法、档位放行、能力 Active；不写可见界面、不装载。</zh-CN>
 *   <en>Server-side entry source of truth: entries derive only from a manifest's desktopEntry and require an admissible manifest, an allowed profile and an Active capability; no UI write and no mounting.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalEntrySource
{
    private PortalEntrySource()
    {
    }

    /**
     * <lang>
     *   <zh-CN>解析入口：清单合法、档位放行、能力解析为 Active 时返回 desktopEntry，否则低敏拒绝。</zh-CN>
     *   <en>Resolves an entry: returns desktopEntry when the manifest is admissible, the profile allows it and the capability is Active; otherwise rejects with a display-safe message.</en>
     * </lang>
     *
     * @param manifest 模块清单
     * @param allowlist Profile 允许集
     * @param profile 活动档位
     * @return 入口声明或拒绝结果
     */
    public static PortalServiceResult<String> resolve(PortalModuleManifest manifest,
            PortalProfileAllowlist allowlist, String profile)
    {
        PortalServiceResult<Boolean> admissible = PortalModuleManifestValidator.validate(manifest);
        if (!admissible.isSuccess())
        {
            return PortalServiceResult.fail("模块清单未通过校验，入口不解析。");
        }
        String moduleKind = manifest.getModuleKind() == null
                ? PortalModuleManifestValidator.MODULE_KIND_CORE : manifest.getModuleKind();
        if (allowlist == null || !allowlist.isAllowed(profile, manifest.getPackageId(), moduleKind))
        {
            return PortalServiceResult.fail("模块在当前档位未放行，入口不解析。");
        }
        if (PortalCapabilityRegistry.tryGet(manifest.getCapability()) == null)
        {
            return PortalServiceResult.fail("模块声明的能力未登记，入口不解析。");
        }
        return PortalServiceResult.ok(manifest.getDesktopEntry());
    }
}
