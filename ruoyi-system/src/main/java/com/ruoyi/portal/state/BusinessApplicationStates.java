package com.ruoyi.portal.state;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>业务申请模块八状态与照搬清单九条迁移边的 Java 守卫。只判定迁移合法性，不写库、不写事件。</zh-CN>
 *   <en>Java guard for the eight business-application states and nine transition edges from the source checklist. Decides transition admissibility only; no persistence or event write.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class BusinessApplicationStates
{
    public static final String DRAFT = "Draft";
    public static final String SUBMITTED = "Submitted";
    public static final String IN_REVIEW = "InReview";
    public static final String RETURNED = "Returned";
    public static final String APPROVED = "Approved";
    public static final String REJECTED = "Rejected";
    public static final String WITHDRAWN = "Withdrawn";
    public static final String CLOSED = "Closed";

    private static final Set<String> ALL_STATES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            DRAFT, SUBMITTED, IN_REVIEW, RETURNED, APPROVED, REJECTED, WITHDRAWN, CLOSED)));

    private static final Map<String, Set<String>> NEXT_STATES = buildTransitions();

    private BusinessApplicationStates()
    {
    }

    private static Map<String, Set<String>> buildTransitions()
    {
        Map<String, Set<String>> transitions = new HashMap<String, Set<String>>();
        transitions.put(SUBMITTED, Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
                APPROVED, RETURNED, REJECTED, CLOSED))));
        transitions.put(IN_REVIEW, Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
                APPROVED, RETURNED, REJECTED, CLOSED))));
        transitions.put(RETURNED, Collections.unmodifiableSet(
                new HashSet<String>(Collections.singletonList(SUBMITTED))));
        return Collections.unmodifiableMap(transitions);
    }

    /**
     * <lang>
     *   <zh-CN>状态是否在八值白名单内。</zh-CN>
     *   <en>Whether a state is in the eight-value whitelist.</en>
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
     *   <zh-CN>起点到终点是否属于九条已登记迁移边。</zh-CN>
     *   <en>Whether a from-to pair is one of the nine registered transition edges.</en>
     * </lang>
     *
     * @param from 起点状态
     * @param to 终点状态
     * @return 是否允许迁移
     */
    public static boolean canTransition(String from, String to)
    {
        Set<String> targets = from == null ? null : NEXT_STATES.get(from);
        return targets != null && to != null && targets.contains(to);
    }

    /**
     * <lang>
     *   <zh-CN>校验迁移；不在白名单或不在九条边内统一低敏拒绝，不暴露内部规则表。</zh-CN>
     *   <en>Validates a transition; unknown states or edges are rejected with a display-safe message.</en>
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
            return PortalServiceResult.fail("业务申请状态不在已登记白名单内。");
        }
        if (!canTransition(from, to))
        {
            return PortalServiceResult.fail("业务申请迁移不在已登记九条边内。");
        }
        return PortalServiceResult.ok(Boolean.TRUE);
    }
}
