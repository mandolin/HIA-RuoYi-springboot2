package com.ruoyi.portal.constant;

/**
 * <lang>
 *   <zh-CN>员工资料模块权限键与审计动作的单一事实源。数据库只存角色到键名的映射，不在此处以外定义新键。</zh-CN>
 *   <en>Single source of truth for employee-profile permission keys and audit actions. The database stores only role-to-key mappings.</en>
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

    private PortalPermissionKeys()
    {
    }

    /**
     * <lang>
     *   <zh-CN>调用方持有任一所需权限键时返回真；空集合视为无权限。</zh-CN>
     *   <en>Returns true when the caller holds any required key; an empty set grants nothing.</en>
     * </lang>
     *
     * @param held 调用方持有的权限键集合
     * @param required 所需权限键
     * @return 是否命中任一所需键
     */
    public static boolean hasAny(java.util.Set<String> held, String... required)
    {
        if (held == null || held.isEmpty() || required == null || required.length == 0)
        {
            return false;
        }
        for (String key : required)
        {
            if (held.contains(key))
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
