package com.ruoyi.portal.state;

import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>请假与报销模块状态守卫：两表状态默认 Pending、模块内无审批，故只校验 Pending 单值白名单，不构造迁移表。</zh-CN>
 *   <en>Status guard for leave and expense: both default to Pending and have no in-module approval, so only the single-value whitelist is checked.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class LeaveExpenseStates
{
    public static final String PENDING = "Pending";

    private LeaveExpenseStates()
    {
    }

    /**
     * <lang>
     *   <zh-CN>状态是否为 Pending。</zh-CN>
     *   <en>Whether a status is Pending.</en>
     * </lang>
     *
     * @param status 状态
     * @return 是否允许
     */
    public static boolean isAllowedStatus(String status)
    {
        return PENDING.equals(status);
    }

    /**
     * <lang>
     *   <zh-CN>校验状态为 Pending；其他值低敏拒绝。</zh-CN>
     *   <en>Validates that a status is Pending; other values are rejected with a display-safe message.</en>
     * </lang>
     *
     * @param status 状态
     * @return 校验结果
     */
    public static PortalServiceResult<Boolean> validateStatus(String status)
    {
        if (!isAllowedStatus(status))
        {
            return PortalServiceResult.fail("请假或报销状态不在已登记白名单内。");
        }
        return PortalServiceResult.ok(Boolean.TRUE);
    }
}
