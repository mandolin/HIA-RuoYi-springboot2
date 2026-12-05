package com.ruoyi.portal.capability;

/**
 * <lang>
 *   <zh-CN>稳定能力键的单一事实源。能力是权威词表里的抽象分类，模块只能单向声明已登记能力；
 *   第 1 层 Foundation 的公告通知由 W-hry-P26 裁定登记，供独立模块首证。</zh-CN>
 *   <en>Single source of truth for stable capability keys. Capabilities are authoritative classifications; modules only declare them.
 *   The Foundation-layer announcement capability is registered per W-hry-P26 for the first independent-module proof.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalCapabilityKeys
{
    public static final String COLLABORATION = "BasicBusiness.Collaboration";
    public static final String APPLICATION_REQUEST = "BasicBusiness.ApplicationRequest";
    public static final String EMPLOYEE_PROFILE_CONFIRM = "BasicBusiness.EmployeeProfileConfirm";
    public static final String EMPLOYEE_PROFILE_CORRECTION = "BasicBusiness.EmployeeProfileCorrectionRequest";
    public static final String LEAVE_REQUEST = "BasicBusiness.LeaveRequest";
    public static final String EXPENSE_REIMBURSEMENT = "BasicBusiness.ExpenseReimbursement";
    public static final String FORM_BUILDER = "BasicBusiness.FormBuilder";

    public static final String ANNOUNCEMENT = "Foundation.Announcement";

    public static final String LAYER_FOUNDATION = "Foundation";
    public static final String LAYER_BASIC_BUSINESS = "BasicBusiness";
    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_PLANNED = "Planned";
    public static final String STATUS_DEPRECATED = "Deprecated";

    private PortalCapabilityKeys()
    {
    }
}
