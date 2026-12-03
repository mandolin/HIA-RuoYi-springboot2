package com.ruoyi.portal.constant;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * <lang>
 *   <zh-CN>员工资料更正的四字段白名单与四状态白名单。白名单外字段在入口拒绝，不写库。</zh-CN>
 *   <en>Whitelists for the four correction fields and four request statuses. Fields outside the whitelist are rejected at the entry point.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class EmployeeProfileFieldWhitelist
{
    public static final String DISPLAY_NAME = "DisplayName";
    public static final String PREFERRED_NAME = "PreferredName";
    public static final String WORK_EMAIL = "WorkEmail";
    public static final String ORGANIZATION_DISPLAY_NAME = "OrganizationDisplayName";

    public static final String STATUS_SUBMITTED = "Submitted";
    public static final String STATUS_REVIEWED = "Reviewed";
    public static final String STATUS_CLOSED = "Closed";
    public static final String STATUS_REJECTED = "Rejected";

    private static final Set<String> FIELDS = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList(DISPLAY_NAME, PREFERRED_NAME, WORK_EMAIL, ORGANIZATION_DISPLAY_NAME)));
    private static final Set<String> STATUSES = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList(STATUS_SUBMITTED, STATUS_REVIEWED, STATUS_CLOSED, STATUS_REJECTED)));
    private static final Set<String> REVIEW_TARGETS = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList(STATUS_REVIEWED, STATUS_CLOSED, STATUS_REJECTED)));

    private EmployeeProfileFieldWhitelist()
    {
    }

    /**
     * <lang>
     *   <zh-CN>字段是否在四字段白名单内，按 Ordinal 精确匹配。</zh-CN>
     *   <en>Whether a field is in the four-field whitelist, using ordinal exact match.</en>
     * </lang>
     *
     * @param fieldName 字段名
     * @return 是否允许
     */
    public static boolean isAllowedField(String fieldName)
    {
        return fieldName != null && FIELDS.contains(fieldName);
    }

    /**
     * <lang>
     *   <zh-CN>状态是否在四状态白名单内。</zh-CN>
     *   <en>Whether a status is in the four-status whitelist.</en>
     * </lang>
     *
     * @param status 状态
     * @return 是否允许
     */
    public static boolean isAllowedStatus(String status)
    {
        return status != null && STATUSES.contains(status);
    }

    /**
     * <lang>
     *   <zh-CN>目标状态是否是审核可下达的 Reviewed/Closed/Rejected。</zh-CN>
     *   <en>Whether a target status can be set by a review action.</en>
     * </lang>
     *
     * @param status 目标状态
     * @return 是否允许审核下达
     */
    public static boolean isReviewTarget(String status)
    {
        return status != null && REVIEW_TARGETS.contains(status);
    }
}
