package com.ruoyi.portal.state;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>待办模块五状态与活动/终态分类的 Java 守卫。源规格未给出逐条迁移边，本类只校验状态白名单，不构造迁移表。</zh-CN>
 *   <en>Java guard for the five work-item states and active/terminal classification. The source specification contains no transition-edge list, so this class validates the state whitelist only.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class WorkItemStates
{
    public static final String OPEN = "Open";
    public static final String IN_PROGRESS = "InProgress";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";
    public static final String EXPIRED = "Expired";

    private static final Set<String> ALL_STATES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            OPEN, IN_PROGRESS, COMPLETED, CANCELLED, EXPIRED)));
    private static final Set<String> ACTIVE_STATES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            OPEN, IN_PROGRESS)));
    private static final Set<String> TERMINAL_STATES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            COMPLETED, CANCELLED, EXPIRED)));

    private WorkItemStates()
    {
    }

    /**
     * <lang>
     *   <zh-CN>状态是否在五值白名单内。</zh-CN>
     *   <en>Whether a state is in the five-value whitelist.</en>
     * </lang>
     *
     * @param state 状态
     * @return 是否允许
     */
    public static boolean isAllowedState(String state)
    {
        return state != null && ALL_STATES.contains(state);
    }

    /**
     * <lang>
     *   <zh-CN>状态是否为活动态 Open/InProgress。</zh-CN>
     *   <en>Whether a state is active (Open/InProgress).</en>
     * </lang>
     *
     * @param state 状态
     * @return 是否活动态
     */
    public static boolean isActive(String state)
    {
        return state != null && ACTIVE_STATES.contains(state);
    }

    /**
     * <lang>
     *   <zh-CN>状态是否为终态 Completed/Cancelled/Expired。</zh-CN>
     *   <en>Whether a state is terminal (Completed/Cancelled/Expired).</en>
     * </lang>
     *
     * @param state 状态
     * @return 是否终态
     */
    public static boolean isTerminal(String state)
    {
        return state != null && TERMINAL_STATES.contains(state);
    }

    /**
     * <lang>
     *   <zh-CN>校验状态在五值白名单内；不在白名单统一低敏拒绝。</zh-CN>
     *   <en>Validates a state against the five-value whitelist with a display-safe rejection.</en>
     * </lang>
     *
     * @param state 状态
     * @return 校验结果
     */
    public static PortalServiceResult<Boolean> validateState(String state)
    {
        if (!isAllowedState(state))
        {
            return PortalServiceResult.fail("待办状态不在已登记白名单内。");
        }
        return PortalServiceResult.ok(Boolean.TRUE);
    }
}
