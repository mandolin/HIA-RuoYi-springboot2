package com.ruoyi.portal.state;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>协同事项模块八状态、九动作与照搬清单十五条迁移边的 Java 守卫。只判定迁移合法性，不写库、不写事件。</zh-CN>
 *   <en>Java guard for the eight collaboration-item states, nine actions and fifteen transition edges from the source checklist. Decides transition admissibility only; no persistence or event write.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class CollaborationItemStates
{
    public static final String DRAFT = "Draft";
    public static final String SUBMITTED = "Submitted";
    public static final String IN_PROGRESS = "InProgress";
    public static final String RETURNED = "Returned";
    public static final String COMPLETED = "Completed";
    public static final String REJECTED = "Rejected";
    public static final String CANCELLED = "Cancelled";
    public static final String CLOSED = "Closed";

    public static final String ACTION_CREATE_DRAFT = "CreateDraft";
    public static final String ACTION_SUBMIT = "Submit";
    public static final String ACTION_START = "Start";
    public static final String ACTION_COMPLETE = "Complete";
    public static final String ACTION_RETURN = "Return";
    public static final String ACTION_RESUBMIT = "Resubmit";
    public static final String ACTION_REJECT = "Reject";
    public static final String ACTION_CANCEL = "Cancel";
    public static final String ACTION_CLOSE = "Close";

    private static final Set<String> ALL_STATES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            DRAFT, SUBMITTED, IN_PROGRESS, RETURNED, COMPLETED, REJECTED, CANCELLED, CLOSED)));

    private static final Set<String> ALL_ACTIONS = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            ACTION_CREATE_DRAFT, ACTION_SUBMIT, ACTION_START, ACTION_COMPLETE, ACTION_RETURN,
            ACTION_RESUBMIT, ACTION_REJECT, ACTION_CANCEL, ACTION_CLOSE)));

    private static final Set<String> TRANSITIONS = buildTransitions();

    private CollaborationItemStates()
    {
    }

    private static Set<String> buildTransitions()
    {
        Set<String> edges = new HashSet<String>();
        edges.add(edge(DRAFT, ACTION_SUBMIT, SUBMITTED));
        edges.add(edge(SUBMITTED, ACTION_START, IN_PROGRESS));
        edges.add(edge(SUBMITTED, ACTION_COMPLETE, COMPLETED));
        edges.add(edge(IN_PROGRESS, ACTION_COMPLETE, COMPLETED));
        edges.add(edge(SUBMITTED, ACTION_RETURN, RETURNED));
        edges.add(edge(IN_PROGRESS, ACTION_RETURN, RETURNED));
        edges.add(edge(RETURNED, ACTION_RESUBMIT, SUBMITTED));
        edges.add(edge(SUBMITTED, ACTION_REJECT, REJECTED));
        edges.add(edge(IN_PROGRESS, ACTION_REJECT, REJECTED));
        edges.add(edge(DRAFT, ACTION_CANCEL, CANCELLED));
        edges.add(edge(SUBMITTED, ACTION_CANCEL, CANCELLED));
        edges.add(edge(RETURNED, ACTION_CANCEL, CANCELLED));
        edges.add(edge(COMPLETED, ACTION_CLOSE, CLOSED));
        edges.add(edge(REJECTED, ACTION_CLOSE, CLOSED));
        edges.add(edge(CANCELLED, ACTION_CLOSE, CLOSED));
        return Collections.unmodifiableSet(edges);
    }

    private static String edge(String from, String action, String to)
    {
        return from + "|" + action + "|" + to;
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
     *   <zh-CN>动作是否在九值白名单内；CreateDraft 建项动作不在任何迁移边中。</zh-CN>
     *   <en>Whether an action is in the nine-value whitelist; CreateDraft creates an item and is not part of any edge.</en>
     * </lang>
     *
     * @param action 动作键
     * @return 是否允许
     */
    public static boolean isAllowedAction(String action)
    {
        return action != null && ALL_ACTIONS.contains(action);
    }

    /**
     * <lang>
     *   <zh-CN>起点、动作、终点是否属于十五条已登记迁移边。</zh-CN>
     *   <en>Whether a from-action-to triple is one of the fifteen registered transition edges.</en>
     * </lang>
     *
     * @param from 起点状态
     * @param action 动作键
     * @param to 终点状态
     * @return 是否允许迁移
     */
    public static boolean canTransition(String from, String action, String to)
    {
        return from != null && action != null && to != null
                && TRANSITIONS.contains(edge(from, action, to));
    }

    /**
     * <lang>
     *   <zh-CN>校验迁移；状态、动作或迁移边不在白名单内统一低敏拒绝。</zh-CN>
     *   <en>Validates a transition; unknown state, action or edge is rejected with a display-safe message.</en>
     * </lang>
     *
     * @param from 起点状态
     * @param action 动作键
     * @param to 终点状态
     * @return 校验结果
     */
    public static PortalServiceResult<Boolean> validateTransition(String from, String action, String to)
    {
        if (!isAllowedState(from) || !isAllowedState(to) || !isAllowedAction(action))
        {
            return PortalServiceResult.fail("协同事项状态或动作不在已登记白名单内。");
        }
        if (!canTransition(from, action, to))
        {
            return PortalServiceResult.fail("协同事项迁移不在已登记十五条边内。");
        }
        return PortalServiceResult.ok(Boolean.TRUE);
    }
}
