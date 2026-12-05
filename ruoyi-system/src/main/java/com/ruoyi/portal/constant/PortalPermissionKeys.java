package com.ruoyi.portal.constant;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * <lang>
 *   <zh-CN>Portal 业务权限键与审计动作的单一事实源。数据库只存角色到键名的映射，不在此处以外定义新键；未知键拒绝，比对忽略大小写与首尾空白。</zh-CN>
 *   <en>Single source of truth for Portal business permission keys and audit actions. The database stores only role-to-key mappings; unknown keys are rejected and comparison ignores case and surrounding whitespace.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalPermissionKeys
{
    public static final String CONFIRM_VIEW = "EmployeeProfileConfirm.View";
    public static final String CONFIRM_CONFIRM = "EmployeeProfileConfirm.Confirm";
    public static final String CONFIRM_ADMIN = "EmployeeProfileConfirm.Admin";

    public static final String CORRECTION_VIEW = "EmployeeProfileCorrectionRequest.View";
    public static final String CORRECTION_SUBMIT = "EmployeeProfileCorrectionRequest.Submit";
    public static final String CORRECTION_REVIEW = "EmployeeProfileCorrectionRequest.Review";
    public static final String CORRECTION_CANCEL = "EmployeeProfileCorrectionRequest.Cancel";
    public static final String CORRECTION_ADMIN = "EmployeeProfileCorrectionRequest.Admin";

    public static final String BUSINESS_APPLICATION_SUBMIT = "Business.Application.Submit";
    public static final String BUSINESS_APPLICATION_VIEW_OWN = "Business.Application.ViewOwn";
    public static final String BUSINESS_APPLICATION_REVIEW = "Business.Application.Review";
    public static final String BUSINESS_APPLICATION_ADMIN = "Business.Application.Admin";

    public static final String ANNOUNCEMENT_PUBLISH = "Announcement.Publish";
    public static final String ANNOUNCEMENT_VIEW = "Announcement.View";
    public static final String ANNOUNCEMENT_MARK_READ = "Announcement.MarkRead";

    public static final String AUDIT_CATEGORY_BUSINESS_MODULE = "BusinessModule";
    public static final String AUDIT_ACTION_ACCESS_DENIED = "AccessDenied";
    public static final String AUDIT_ACTION_PROFILE_CONFIRMED = "EmployeeProfileConfirmed";
    public static final String AUDIT_ACTION_CORRECTION_REQUESTED = "EmployeeProfileCorrectionRequested";
    public static final String AUDIT_ACTION_CORRECTION_REVIEWED = "EmployeeProfileCorrectionReviewed";
    public static final String AUDIT_OUTCOME_SUCCESS = "Success";
    public static final String AUDIT_OUTCOME_FAILURE = "Failure";
    public static final String AUDIT_TARGET_TYPE_REQUEST = "Request";
    public static final String AUDIT_TARGET_TYPE_CONFIRMATION = "EmployeeProfileConfirmation";
    public static final String AUDIT_TARGET_TYPE_CORRECTION = "EmployeeProfileCorrectionRequest";

    private static final Set<String> KNOWN_PERMISSION_KEYS = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList(
                    CONFIRM_VIEW, CONFIRM_CONFIRM, CONFIRM_ADMIN,
                    CORRECTION_VIEW, CORRECTION_SUBMIT, CORRECTION_REVIEW, CORRECTION_CANCEL, CORRECTION_ADMIN,
                    BUSINESS_APPLICATION_SUBMIT, BUSINESS_APPLICATION_VIEW_OWN,
                    BUSINESS_APPLICATION_REVIEW, BUSINESS_APPLICATION_ADMIN,
                    ANNOUNCEMENT_PUBLISH, ANNOUNCEMENT_VIEW, ANNOUNCEMENT_MARK_READ)));
    private static final Map<String, String> KNOWN_BY_LOOKUP = buildKnownByLookup();

    private PortalPermissionKeys()
    {
    }

    private static Map<String, String> buildKnownByLookup()
    {
        Map<String, String> lookup = new HashMap<String, String>();
        for (String key : KNOWN_PERMISSION_KEYS)
        {
            lookup.put(lookupKey(key), key);
        }
        return Collections.unmodifiableMap(lookup);
    }

    private static String lookupKey(String key)
    {
        return key.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * <lang>
     *   <zh-CN>权限键是否已在本类登记；忽略大小写与首尾空白，未在代码登记的键一律视为未知。</zh-CN>
     *   <en>Whether a permission key is registered here; case and whitespace insensitive, unregistered keys are unknown.</en>
     * </lang>
     *
     * @param key 权限键
     * @return 是否已登记
     */
    public static boolean isKnownPermissionKey(String key)
    {
        return key != null && KNOWN_BY_LOOKUP.containsKey(lookupKey(key));
    }

    /**
     * <lang>
     *   <zh-CN>调用方持有任一已登记所需键时返回真；未知键、空集合均不授权，比对忽略大小写与首尾空白。</zh-CN>
     *   <en>Returns true when the caller holds any registered required key; unknown keys and empty sets grant nothing; comparison ignores case and whitespace.</en>
     * </lang>
     *
     * @param held 调用方持有的权限键集合（来自角色映射）
     * @param required 所需权限键
     * @return 是否命中任一已登记所需键
     */
    public static boolean hasAny(Set<String> held, String... required)
    {
        if (held == null || held.isEmpty() || required == null || required.length == 0)
        {
            return false;
        }
        Set<String> normalized = new HashSet<String>();
        for (String key : held)
        {
            if (key == null)
            {
                continue;
            }
            String canonical = KNOWN_BY_LOOKUP.get(lookupKey(key));
            if (canonical != null)
            {
                normalized.add(canonical);
            }
        }
        if (normalized.isEmpty())
        {
            return false;
        }
        for (String key : required)
        {
            if (key == null)
            {
                continue;
            }
            String canonical = KNOWN_BY_LOOKUP.get(lookupKey(key));
            if (canonical != null && normalized.contains(canonical))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * <lang>
     *   <zh-CN>生成只写权限键的低敏越权摘要，不写用户身份或请求正文。</zh-CN>
     *   <en>Builds a low-sensitivity denial summary containing only permission keys.</en>
     * </lang>
     *
     * @param prefix 动作描述
     * @param required 所需权限键
     * @return 摘要
     */
    public static String denialSummary(String prefix, String... required)
    {
        StringBuilder builder = new StringBuilder(prefix == null ? "Denied" : prefix);
        builder.append(". RequiredAny=");
        if (required != null)
        {
            for (int index = 0; index < required.length; index++)
            {
                if (index > 0)
                {
                    builder.append("|");
                }
                builder.append(required[index]);
            }
        }
        return builder.toString();
    }
}
