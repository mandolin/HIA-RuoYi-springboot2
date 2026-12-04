package com.ruoyi.portal.state;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>资料更正模块四状态 Java 守卫：Submitted 可审核下达 Reviewed/Closed/Rejected，其他迁移拒绝。不写库、不写审计。</zh-CN>
 *   <en>Java guard for the four profile-correction states: Submitted may transition to Reviewed/Closed/Rejected; other transitions are rejected. No persistence or audit write.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class ProfileCorrectionStates
{
    public static final String SUBMITTED = "Submitted";
    public static final String REVIEWED = "Reviewed";
    public static final String CLOSED = "Closed";
    public static final String REJECTED = "Rejected";

    private static final Set<String> ALL_STATES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            SUBMITTED, REVIEWED, CLOSED, REJECTED)));
    private static final Set<String> REVIEW_TARGETS = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            REVIEWED, CLOSED, REJECTED)));

    private ProfileCorrectionStates()
    {
    }

    /**
     * <lang>
     *   <zh-CN>状态是否在四值白名单内。</zh-CN>
     *   <en>Whether a state is in the four-value whitelist.</en>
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
     *   <zh-CN>目标状态是否可由审核动作下达。</zh-CN>
     *   <en>Whether a target state can be set by a review action.</en>
     * </lang>
     *
     * @param state 目标状态
     * @return 是否允许审核下达
     */
    public static boolean isReviewTarget(String state)
    {
        return state != null && REVIEW_TARGETS.contains(state);
    }

    /**
     * <lang>
     *   <zh-CN>起点是否 Submitted 且终点为审核可下达状态。</zh-CN>
     *   <en>Whether the source is Submitted and the target is a review-allowed state.</en>
     * </lang>
     *
     * @param from 起点状态
     * @param to 终点状态
     * @return 是否允许迁移
     */
    public static boolean canTransition(String from, String to)
    {
        return SUBMITTED.equals(from) && isReviewTarget(to);
    }

    /**
     * <lang>
     *   <zh-CN>校验迁移；非 Submitted 起点或非审核可下达终点统一低敏拒绝。</zh-CN>
     *   <en>Validates a transition; a non-Submitted source or non-review target is rejected with a display-safe message.</en>
     * </lang>
     *
     * @param from 起点状态
     * @param to 终点状态
     * @return 校验结果
     */
    public static PortalServiceResult<Boolean> validateTransition(String from, String to)
    {
        if (!isAllowedState(from) || !isAllowedState(to))
        {
            return PortalServiceResult.fail("资料更正状态不在已登记白名单内。");
        }
        if (!canTransition(from, to))
        {
            return PortalServiceResult.fail("资料更正迁移不在已登记规则内。");
        }
        return PortalServiceResult.ok(Boolean.TRUE);
    }
}
