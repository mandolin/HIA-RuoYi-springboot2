package com.ruoyi.portal.module;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * <lang>
 *   <zh-CN>卸载顺序契约：按依赖逆序清理实例、回收无引用定义、删包状态、移除空页签。
 *   只表达顺序，不执行 SQL、不在运行期删除审计记录；保留策略沿用 V5 在线 180 天 + 归档 730 天。</zh-CN>
 *   <en>Uninstall order contract: clear instances in reverse dependency order, reclaim unreferenced definitions,
 *   delete package state and remove empty tabs. Expresses order only; no SQL execution and no runtime audit deletion.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalUninstallPlan
{
    public static final String STEP_MODULES = "PortalCfg_Modules";
    public static final String STEP_MODULE_SETTINGS = "PortalCfg_ModuleSettings";
    public static final String STEP_MODULE_DEFINITIONS = "PortalCfg_ModuleDefinitions";
    public static final String STEP_PACKAGE_STATE = "PortalCfg_ModulePackageStates";
    public static final String STEP_TAB_THEME_OVERRIDES = "PortalCfg_TabThemeOverrides";
    public static final String STEP_TABS = "PortalCfg_Tabs";
    public static final String STEP_GLOBALS = "PortalCfg_Globals";

    private static final List<String> ORDER = Collections.unmodifiableList(Arrays.asList(
            STEP_MODULE_SETTINGS,
            STEP_MODULES,
            STEP_MODULE_DEFINITIONS,
            STEP_PACKAGE_STATE,
            STEP_TAB_THEME_OVERRIDES,
            STEP_TABS,
            STEP_GLOBALS));

    private PortalUninstallPlan()
    {
    }

    /**
     * <lang>
     *   <zh-CN>返回卸载清理顺序（不可修改），从子表到父表、与安装顺序对称。</zh-CN>
     *   <en>Returns the uninstall cleanup order (unmodifiable), from child tables to parents, symmetric with installation.</en>
     * </lang>
     *
     * @return 清理顺序
     */
    public static List<String> order()
    {
        return ORDER;
    }

    /**
     * <lang>
     *   <zh-CN>校验顺序契约完整：七步均出现且 ModuleSettings 在 Modules 之前、Tabs 在 Globals 之前。</zh-CN>
     *   <en>Validates the order contract: all seven steps present, ModuleSettings before Modules and Tabs before Globals.</en>
     * </lang>
     *
     * @param steps 待校验顺序
     * @return 是否完整且符合依赖逆序
     */
    public static boolean isValidOrder(List<String> steps)
    {
        if (steps == null || steps.size() != ORDER.size())
        {
            return false;
        }
        List<String> copy = new ArrayList<String>(steps);
        return ORDER.equals(copy)
                && copy.indexOf(STEP_MODULE_SETTINGS) < copy.indexOf(STEP_MODULES)
                && copy.indexOf(STEP_TABS) < copy.indexOf(STEP_GLOBALS);
    }
}
