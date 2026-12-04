package com.ruoyi.portal.capability;

import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>模块能力声明校验器：只判定能否声明，不返回权限、不依据来源或声明授权。未知能力与非 Active 能力拒绝。</zh-CN>
 *   <en>Validator for module capability declarations: decides whether a declaration is admissible, never grants permissions and never relies on origin or declaration for authorization.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class ModuleCapabilityDeclarationValidator
{
    private ModuleCapabilityDeclarationValidator()
    {
    }

    /**
     * <lang>
     *   <zh-CN>校验声明：标识非空、能力在封闭词表内且为 Active。</zh-CN>
     *   <en>Validates that identifiers are non-blank and the capability resolves in the closed vocabulary with Active status.</en>
     * </lang>
     *
     * @param declaration 模块声明
     * @return 校验结果（只表示能否声明，不表示授权）
     */
    public static PortalServiceResult<Boolean> validate(ModuleCapabilityDeclaration declaration)
    {
        if (declaration == null)
        {
            return PortalServiceResult.fail("缺少模块能力声明。");
        }
        if (isBlank(declaration.getPackageId()) || isBlank(declaration.getCapabilityId()))
        {
            return PortalServiceResult.fail("模块标识与能力标识不能为空。");
        }
        PortalCapabilityDefinition definition = PortalCapabilityRegistry.tryGet(declaration.getCapabilityId());
        if (definition == null)
        {
            return PortalServiceResult.fail("未知能力条目，声明被拒绝。");
        }
        if (!PortalCapabilityKeys.STATUS_ACTIVE.equals(definition.getStatus()))
        {
            return PortalServiceResult.fail("能力未处于 Active 状态，声明被拒绝。");
        }
        return PortalServiceResult.ok(Boolean.TRUE);
    }

    private static boolean isBlank(String value)
    {
        return value == null || value.trim().isEmpty();
    }
}
