package com.ruoyi.portal.module;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * <lang>
 *   <zh-CN>安装卸载与装载失败的 V5 审计动作清单。Category 只作分类不作授权；Outcome 三值由应用层校验。</zh-CN>
 *   <en>V5 audit action catalog for installation, uninstallation and load failures. Category classifies only and grants no permission; Outcome values are validated by the application layer.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalInstallAuditActions
{
    public static final String CATEGORY_INSTALL = "ModuleInstallation";
    public static final String CATEGORY_UNINSTALL = "ModuleUninstallation";

    public static final String ACTION_INSTALL = "Install";
    public static final String ACTION_UNINSTALL = "Uninstall";
    public static final String ACTION_INSTALL_SKIPPED = "InstallSkipped";
    public static final String ACTION_UNINSTALL_SKIPPED = "UninstallSkipped";
    public static final String ACTION_LOAD_FAILED = "LoadFailed";

    public static final String OUTCOME_SUCCESS = "Success";
    public static final String OUTCOME_FAILURE = "Failure";
    public static final String OUTCOME_SKIPPED = "Skipped";

    private static final Set<String> OUTCOMES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            OUTCOME_SUCCESS, OUTCOME_FAILURE, OUTCOME_SKIPPED)));

    private PortalInstallAuditActions()
    {
    }

    /**
     * <lang>
     *   <zh-CN>动作是否在已登记清单内；清单外动作拒绝，不自创。</zh-CN>
     *   <en>Whether an action is in the registered catalog; unregistered actions are rejected.</en>
     * </lang>
     *
     * @param action 动作名
     * @return 是否已登记
     */
    public static boolean isKnownAction(String action)
    {
        return action != null && (ACTION_INSTALL.equals(action) || ACTION_UNINSTALL.equals(action)
                || ACTION_INSTALL_SKIPPED.equals(action) || ACTION_UNINSTALL_SKIPPED.equals(action)
                || ACTION_LOAD_FAILED.equals(action));
    }

    /**
     * <lang>
     *   <zh-CN>Outcome 是否在 Success/Failure/Skipped 三值白名单内。</zh-CN>
     *   <en>Whether an outcome is in the Success/Failure/Skipped whitelist.</en>
     * </lang>
     *
     * @param outcome 结果值
     * @return 是否允许
     */
    public static boolean isAllowedOutcome(String outcome)
    {
        return outcome != null && OUTCOMES.contains(outcome);
    }
}
