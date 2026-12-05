package com.ruoyi.portal.capability;

import java.util.Collections;
import java.util.List;
import java.util.Arrays;

/**
 * <lang>
 *   <zh-CN>封闭能力词表的不可变注册表。按 Ordinal 精确匹配；未知能力不解析，不降级为默认允许。</zh-CN>
 *   <en>Immutable registry for the closed capability vocabulary. Ordinal exact match; unknown capabilities never resolve.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalCapabilityRegistry
{
    private static final List<PortalCapabilityDefinition> ALL = Collections.unmodifiableList(Arrays.asList(
            new PortalCapabilityDefinition(PortalCapabilityKeys.COLLABORATION,
                    PortalCapabilityKeys.LAYER_BASIC_BUSINESS, PortalCapabilityKeys.STATUS_ACTIVE,
                    "HIA.EnterpriseCapabilityWorkbench", "Business.Collaboration"),
            new PortalCapabilityDefinition(PortalCapabilityKeys.APPLICATION_REQUEST,
                    PortalCapabilityKeys.LAYER_BASIC_BUSINESS, PortalCapabilityKeys.STATUS_ACTIVE,
                    "HIA.BusinessApplicationRequest", "Business.Application"),
            new PortalCapabilityDefinition(PortalCapabilityKeys.EMPLOYEE_PROFILE_CONFIRM,
                    PortalCapabilityKeys.LAYER_BASIC_BUSINESS, PortalCapabilityKeys.STATUS_ACTIVE,
                    "HIA.EmployeeProfileConfirm", "EmployeeProfileConfirm"),
            new PortalCapabilityDefinition(PortalCapabilityKeys.EMPLOYEE_PROFILE_CORRECTION,
                    PortalCapabilityKeys.LAYER_BASIC_BUSINESS, PortalCapabilityKeys.STATUS_ACTIVE,
                    "HIA.EmployeeProfileCorrectionRequest", "EmployeeProfileCorrectionRequest"),
            new PortalCapabilityDefinition(PortalCapabilityKeys.LEAVE_REQUEST,
                    PortalCapabilityKeys.LAYER_BASIC_BUSINESS, PortalCapabilityKeys.STATUS_ACTIVE,
                    "HIA.LeaveRequest", "LeaveRequest"),
            new PortalCapabilityDefinition(PortalCapabilityKeys.EXPENSE_REIMBURSEMENT,
                    PortalCapabilityKeys.LAYER_BASIC_BUSINESS, PortalCapabilityKeys.STATUS_ACTIVE,
                    "HIA.ExpenseReimbursement", "ExpenseReimbursement"),
            new PortalCapabilityDefinition(PortalCapabilityKeys.FORM_BUILDER,
                    PortalCapabilityKeys.LAYER_BASIC_BUSINESS, PortalCapabilityKeys.STATUS_ACTIVE,
                    "HIA.FormBuilder", ""),
            new PortalCapabilityDefinition(PortalCapabilityKeys.ANNOUNCEMENT,
                    PortalCapabilityKeys.LAYER_FOUNDATION, PortalCapabilityKeys.STATUS_ACTIVE,
                    "HIA.Notice", "Announcement")));

    private PortalCapabilityRegistry()
    {
    }

    /**
     * <lang>
     *   <zh-CN>返回全部词表条目（不可修改）。</zh-CN>
     *   <en>Returns all vocabulary entries as an unmodifiable list.</en>
     * </lang>
     *
     * @return 词表条目
     */
    public static List<PortalCapabilityDefinition> all()
    {
        return ALL;
    }

    /**
     * <lang>
     *   <zh-CN>按 Ordinal 精确匹配能力键；未登记返回空。</zh-CN>
     *   <en>Resolves a capability key by ordinal exact match; returns null when unregistered.</en>
     * </lang>
     *
     * @param capabilityId 能力键
     * @return 词表条目或空
     */
    public static PortalCapabilityDefinition tryGet(String capabilityId)
    {
        if (capabilityId == null || capabilityId.isEmpty())
        {
            return null;
        }
        for (PortalCapabilityDefinition definition : ALL)
        {
            if (definition.getCapabilityId().equals(capabilityId))
            {
                return definition;
            }
        }
        return null;
    }
}
