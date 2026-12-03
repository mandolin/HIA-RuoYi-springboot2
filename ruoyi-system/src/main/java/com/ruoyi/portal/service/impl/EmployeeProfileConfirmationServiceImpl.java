package com.ruoyi.portal.service.impl;

import java.util.Date;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.portal.constant.PortalPermissionKeys;
import com.ruoyi.portal.domain.EmployeeProfileConfirmation;
import com.ruoyi.portal.domain.EmployeeProfileSnapshot;
import com.ruoyi.portal.domain.PortalServiceResult;
import com.ruoyi.portal.mapper.EmployeeProfileConfirmationMapper;
import com.ruoyi.portal.service.IEmployeeProfileConfirmationService;
import com.ruoyi.portal.service.IPortalOperationAuditService;

/**
 * <lang>
 *   <zh-CN>资料只读确认实现：只读当前 Active 绑定，确认追加低敏快照，不改员工主数据。</zh-CN>
 *   <en>Read-only confirmation implementation: reads the active binding, appends a low-sensitivity snapshot, never mutates employee master data.</en>
 * </lang>
 *
 * @author ruoyi
 */
@Service
public class EmployeeProfileConfirmationServiceImpl implements IEmployeeProfileConfirmationService
{
    @Autowired
    private EmployeeProfileConfirmationMapper confirmationMapper;

    @Autowired
    private IPortalOperationAuditService auditService;

    @Override
    public PortalServiceResult<EmployeeProfileSnapshot> loadCurrentProfile(Long userId, String actorName, Set<String> permissionKeys)
    {
        if (!PortalPermissionKeys.hasAny(permissionKeys, PortalPermissionKeys.CONFIRM_VIEW,
                PortalPermissionKeys.CONFIRM_CONFIRM, PortalPermissionKeys.CONFIRM_ADMIN))
        {
            auditAccessDenied(actorName, "profile.view");
            return PortalServiceResult.fail("当前用户无权查看员工资料。");
        }
        if (userId == null || userId <= 0)
        {
            return PortalServiceResult.fail("缺少有效的用户编号。");
        }
        EmployeeProfileSnapshot snapshot = confirmationMapper.selectCurrentProfile(userId);
        if (snapshot == null)
        {
            return PortalServiceResult.fail("当前用户没有 Active 员工绑定。");
        }
        return PortalServiceResult.ok(snapshot);
    }

    @Override
    public PortalServiceResult<Long> confirmProfile(Long userId, String actorName, Set<String> permissionKeys)
    {
        if (!PortalPermissionKeys.hasAny(permissionKeys, PortalPermissionKeys.CONFIRM_CONFIRM,
                PortalPermissionKeys.CONFIRM_ADMIN))
        {
            auditAccessDenied(actorName, "profile.confirm");
            return PortalServiceResult.fail("当前用户无权确认员工资料。");
        }
        if (userId == null || userId <= 0)
        {
            return PortalServiceResult.fail("缺少有效的用户编号。");
        }
        EmployeeProfileSnapshot snapshot = confirmationMapper.selectCurrentProfile(userId);
        if (snapshot == null)
        {
            return PortalServiceResult.fail("当前用户没有 Active 员工绑定。");
        }
        String confirmedBy = normalize(actorName, 100);
        if (confirmedBy == null)
        {
            return PortalServiceResult.fail("缺少有效的确认人。");
        }

        EmployeeProfileConfirmation confirmation = new EmployeeProfileConfirmation();
        confirmation.setEmployeeId(snapshot.getEmployeeId());
        confirmation.setUserId(userId);
        confirmation.setBindingId(snapshot.getBindingId());
        confirmation.setConfirmedUtc(new Date());
        confirmation.setConfirmedBy(confirmedBy);
        confirmation.setSnapshotEmployeeCode(normalize(snapshot.getEmployeeCode(), 64));
        confirmation.setSnapshotDisplayName(normalize(snapshot.getDisplayName(), 150));
        confirmation.setSnapshotPreferredName(normalize(snapshot.getPreferredName(), 100));
        confirmation.setSnapshotWorkEmail(normalize(snapshot.getWorkEmail(), 256));
        confirmation.setSnapshotOrganizationDisplayName(normalize(snapshot.getOrganizationDisplayName(), 150));

        if (confirmationMapper.insertConfirmation(confirmation) != 1)
        {
            return PortalServiceResult.fail("确认记录写入失败。");
        }
        auditService.recordSuccess(PortalPermissionKeys.AUDIT_ACTION_PROFILE_CONFIRMED, confirmedBy,
                PortalPermissionKeys.AUDIT_TARGET_TYPE_CONFIRMATION, String.valueOf(confirmation.getConfirmationId()),
                "Employee profile confirmed. EmployeeId=" + snapshot.getEmployeeId());
        return PortalServiceResult.ok(confirmation.getConfirmationId());
    }

    private void auditAccessDenied(String actorName, String targetId)
    {
        auditService.recordAccessDenied(actorName, targetId, PortalPermissionKeys.denialSummary(
                "Employee profile confirmation denied", PortalPermissionKeys.CONFIRM_VIEW,
                PortalPermissionKeys.CONFIRM_CONFIRM, PortalPermissionKeys.CONFIRM_ADMIN));
    }

    private static String normalize(String value, int maxLength)
    {
        if (value == null)
        {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty())
        {
            return null;
        }
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}
