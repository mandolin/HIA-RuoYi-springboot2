package com.ruoyi.portal.module;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.ruoyi.portal.capability.PortalCapabilityDefinition;
import com.ruoyi.portal.capability.PortalCapabilityKeys;
import com.ruoyi.portal.capability.PortalCapabilityRegistry;
import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>模块清单校验器：校验字段形态、禁止字段、资源防逃逸与能力可解析；声明合法不等于授权。</zh-CN>
 *   <en>Validator for module manifests: checks field shape, forbidden fields, resource traversal and capability resolution; an admissible declaration grants no permission.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalModuleManifestValidator
{
    public static final int SCHEMA_VERSION_1 = 1;
    public static final int SCHEMA_VERSION_2 = 2;
    public static final String MODULE_KIND_CORE = "Core";
    public static final String MODULE_KIND_INDEPENDENT = "Independent";

    private static final Set<String> FORBIDDEN_FIELDS = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            "script", "scripts", "externalUrl", "externalUrls", "assembly", "assemblies", "packageUrl")));

    private PortalModuleManifestValidator()
    {
    }

    /**
     * <lang>
     *   <zh-CN>字段名是否为禁止字段；禁止字段出现即整组拒绝。</zh-CN>
     *   <en>Whether a field name is forbidden; any occurrence rejects the whole manifest.</en>
     * </lang>
     *
     * @param fieldName 字段名
     * @return 是否禁止
     */
    public static boolean isForbiddenField(String fieldName)
    {
        return fieldName != null && FORBIDDEN_FIELDS.contains(fieldName);
    }

    /**
     * <lang>
     *   <zh-CN>校验清单：字段非空、schema 为 1/2、moduleKind 合法、packageId 为 HIA.PascalCase、资源无逃逸、capability 可解析且 Active。packageId 标识谁提供、capability 标识服务哪个能力，两者不要求相等；只表示能否进入装载流程，不授权。</zh-CN>
     *   <en>Validates a manifest: non-blank fields, schema 1/2, module kind, HIA.PascalCase packageId, resource containment and a resolvable Active capability. packageId identifies the provider and capability the served ability; they need not match. Admissibility only; no permission granted.</en>
     * </lang>
     *
     * @param manifest 清单
     * @return 校验结果（只表示声明是否合法，不表示授权）
     */
    public static PortalServiceResult<Boolean> validate(PortalModuleManifest manifest)
    {
        if (manifest == null)
        {
            return PortalServiceResult.fail("缺少模块清单。");
        }
        if (manifest.getSchemaVersion() != SCHEMA_VERSION_1 && manifest.getSchemaVersion() != SCHEMA_VERSION_2)
        {
            return PortalServiceResult.fail("清单结构版本不被支持。");
        }
        if (isBlank(manifest.getPackageId()) || isBlank(manifest.getDisplayName())
                || isBlank(manifest.getMinimumPortalVersion()) || isBlank(manifest.getDesktopEntry()))
        {
            return PortalServiceResult.fail("清单必填字段不能为空。");
        }
        if (!isHiaPackageId(manifest.getPackageId()))
        {
            return PortalServiceResult.fail("模块标识格式不被支持。");
        }
        String moduleKind = manifest.getModuleKind() == null ? MODULE_KIND_CORE : manifest.getModuleKind();
        if (!MODULE_KIND_CORE.equals(moduleKind) && !MODULE_KIND_INDEPENDENT.equals(moduleKind))
        {
            return PortalServiceResult.fail("模块类型不被支持。");
        }
        for (String resource : manifest.getResources())
        {
            if (!isContainedResource(resource))
            {
                return PortalServiceResult.fail("资源路径越界，清单被拒绝。");
            }
        }
        PortalCapabilityDefinition definition = PortalCapabilityRegistry.tryGet(manifest.getCapability());
        if (definition == null)
        {
            return PortalServiceResult.fail("清单声明的能力未登记。");
        }
        if (!PortalCapabilityKeys.STATUS_ACTIVE.equals(definition.getStatus()))
        {
            return PortalServiceResult.fail("清单声明的能力未处于 Active 状态。");
        }
        return PortalServiceResult.ok(Boolean.TRUE);
    }

    private static boolean isHiaPackageId(String packageId)
    {
        if (!packageId.startsWith("HIA.") || packageId.length() <= 4)
        {
            return false;
        }
        for (int index = 4; index < packageId.length(); index++)
        {
            char current = packageId.charAt(index);
            boolean upperOrDigit = current >= 'A' && current <= 'Z' || current >= '0' && current <= '9';
            boolean lower = current >= 'a' && current <= 'z';
            if (!upperOrDigit && !lower)
            {
                return false;
            }
        }
        return true;
    }

    private static boolean isContainedResource(String resource)
    {
        if (isBlank(resource))
        {
            return false;
        }
        String normalized = resource.replace('\\', '/');
        if (normalized.startsWith("/") || normalized.contains("..") || normalized.contains(":"))
        {
            return false;
        }
        return true;
    }

    private static boolean isBlank(String value)
    {
        return value == null || value.trim().isEmpty();
    }
}
