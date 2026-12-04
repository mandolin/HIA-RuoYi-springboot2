package com.ruoyi.portal.service.impl;

import java.util.Date;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.portal.constant.EmployeeProfileFieldWhitelist;
import com.ruoyi.portal.constant.PortalPermissionKeys;
import com.ruoyi.portal.domain.EmployeeProfileCorrectionRequest;
import com.ruoyi.portal.domain.EmployeeProfileSnapshot;
import com.ruoyi.portal.domain.PortalServiceResult;
import com.ruoyi.portal.mapper.EmployeeProfileConfirmationMapper;
import com.ruoyi.portal.mapper.EmployeeProfileCorrectionRequestMapper;
import com.ruoyi.portal.service.IEmployeeProfileCorrectionRequestService;
import com.ruoyi.portal.service.IPortalOperationAuditService;
import com.ruoyi.portal.state.ProfileCorrectionStates;

/**
 * <lang>
 *   <zh-CN>资料更正申请实现：四字段白名单、四状态迁移，只写申请与审核状态，不回写员工主数据。</zh-CN>
 *   <en>Correction request implementation with four-field whitelist and four statuses; request state only, no employee master data write-back.</en>
 * </lang>
 *
 * @author ruoyi
 */
@Service
public class EmployeeProfileCorrectionRequestServiceImpl implements IEmployeeProfileCorrectionRequestService
{
    @Autowired
    private EmployeeProfileCorrectionRequestMapper correctionMapper;

    @Autowired
    private EmployeeProfileConfirmationMapper confirmationMapper;

    @Autowired
    private IPortalOperationAuditService auditService;

    @Override
    public PortalServiceResult<Long> submitRequest(Long userId, String actorName, Set<String> permissionKeys,
            String fieldName, String proposedValue, String note)
    {
        if (!PortalPermissionKeys.hasAny(permissionKeys, PortalPermissionKeys.CORRECTION_SUBMIT,
                PortalPermissionKeys.CORRECTION_ADMIN))
        {
            auditDenied(actorName, "correction.submit", PortalPermissionKeys.CORRECTION_SUBMIT,
                    PortalPermissionKeys.CORRECTION_ADMIN);
            return PortalServiceResult.fail("当前用户无权提交资料更正申请。");
        }
        if (!EmployeeProfileFieldWhitelist.isAllowedField(fieldName))
        {
            return PortalServiceResult.fail("不支持的资料字段。");
        }
        String proposed = normalize(proposedValue, 512);
        if (proposed == null)
        {
            return PortalServiceResult.fail("拟改值不能为空。");
        }
        if (userId == null || userId <= 0)
        {
            return PortalServiceResult.fail("缺少有效的用户编号。");
        }
        String submittedBy = normalize(actorName, 100);
        if (submittedBy == null)
        {
            return PortalServiceResult.fail("缺少有效的提交人。");
        }
        EmployeeProfileSnapshot snapshot = confirmationMapper.selectCurrentProfile(userId);
        if (snapshot == null)
        {
            return PortalServiceResult.fail("当前用户没有 Active 员工绑定。");
        }

        EmployeeProfileCorrectionRequest request = new EmployeeProfileCorrectionRequest();
        request.setEmployeeId(snapshot.getEmployeeId());
        request.setUserId(userId);
        request.setBindingId(snapshot.getBindingId());
        request.setSubmittedUtc(new Date());
        request.setSubmittedBy(submittedBy);
        request.setFieldName(fieldName);
        request.setCurrentValueSnapshot(normalize(currentValue(snapshot, fieldName), 512));
        request.setProposedValue(proposed);
        request.setRequestNote(normalize(note, 1000));
        request.setRequestStatus(EmployeeProfileFieldWhitelist.STATUS_SUBMITTED);

        if (correctionMapper.insertRequest(request) != 1)
        {
            return PortalServiceResult.fail("更正申请写入失败。");
        }
        auditService.recordSuccess(PortalPermissionKeys.AUDIT_ACTION_CORRECTION_REQUESTED, submittedBy,
                PortalPermissionKeys.AUDIT_TARGET_TYPE_CORRECTION, String.valueOf(request.getRequestId()),
                "Profile correction requested. Field=" + fieldName + ", EmployeeId=" + snapshot.getEmployeeId());
        return PortalServiceResult.ok(request.getRequestId());
    }

    @Override
    public PortalServiceResult<Boolean> reviewRequest(Long requestId, String targetStatus, String reviewerName,
            String reviewNote, Set<String> permissionKeys)
    {
        if (!EmployeeProfileFieldWhitelist.isReviewTarget(targetStatus))
        {
            return PortalServiceResult.fail("不支持的审核目标状态。");
        }
        boolean closing = EmployeeProfileFieldWhitelist.STATUS_CLOSED.equals(targetStatus);
        if (!PortalPermissionKeys.hasAny(permissionKeys,
                closing ? PortalPermissionKeys.CORRECTION_CANCEL : PortalPermissionKeys.CORRECTION_REVIEW,
                PortalPermissionKeys.CORRECTION_ADMIN))
        {
            auditDenied(reviewerName, "correction.review",
                    closing ? PortalPermissionKeys.CORRECTION_CANCEL : PortalPermissionKeys.CORRECTION_REVIEW,
                    PortalPermissionKeys.CORRECTION_ADMIN);
            return PortalServiceResult.fail("当前用户无权审核该申请。");
        }
        if (requestId == null || requestId <= 0)
        {
            return PortalServiceResult.fail("缺少有效的申请编号。");
        }
        String reviewer = normalize(reviewerName, 100);
        if (reviewer == null)
        {
            return PortalServiceResult.fail("缺少有效的审核人。");
        }
        EmployeeProfileCorrectionRequest current = correctionMapper.selectById(requestId);
        if (current == null)
        {
            return PortalServiceResult.fail("更正申请不存在。");
        }
        PortalServiceResult<Boolean> transition = ProfileCorrectionStates.validateTransition(
                current.getRequestStatus(), targetStatus);
        if (!transition.isSuccess())
        {
            return PortalServiceResult.fail("申请当前状态不允许该审核迁移。");
        }

        EmployeeProfileCorrectionRequest update = new EmployeeProfileCorrectionRequest();
        update.setRequestId(requestId);
        update.setRequestStatus(targetStatus);
        update.setReviewedUtc(new Date());
        update.setReviewedBy(reviewer);
        update.setReviewNote(normalize(reviewNote, 1000));
        if (correctionMapper.reviewRequest(update) != 1)
        {
            return PortalServiceResult.fail("申请已不在 Submitted 状态。");
        }
        auditService.recordSuccess(PortalPermissionKeys.AUDIT_ACTION_CORRECTION_REVIEWED, reviewer,
                PortalPermissionKeys.AUDIT_TARGET_TYPE_CORRECTION, String.valueOf(requestId),
                "Profile correction reviewed. Status=" + targetStatus);
        return PortalServiceResult.ok(Boolean.TRUE);
    }

    @Override
    public PortalServiceResult<Boolean> cancelOwnRequest(Long requestId, Long userId, String actorName, Set<String> permissionKeys)
    {
        if (!PortalPermissionKeys.hasAny(permissionKeys, PortalPermissionKeys.CORRECTION_CANCEL,
                PortalPermissionKeys.CORRECTION_ADMIN))
        {
            auditDenied(actorName, "correction.cancel", PortalPermissionKeys.CORRECTION_CANCEL,
                    PortalPermissionKeys.CORRECTION_ADMIN);
            return PortalServiceResult.fail("当前用户无权撤回该申请。");
        }
        if (requestId == null || requestId <= 0 || userId == null || userId <= 0)
        {
            return PortalServiceResult.fail("缺少有效的申请或用户编号。");
        }
        String actor = normalize(actorName, 100);
        if (actor == null)
        {
            return PortalServiceResult.fail("缺少有效的操作人。");
        }
        int rows = correctionMapper.cancelOwnRequest(requestId, userId, new Date(), actor, "Withdrawn by the requester.");
        if (rows != 1)
        {
            return PortalServiceResult.fail("申请已不存在、非本人提交或不在 Submitted 状态。");
        }
        auditService.recordSuccess(PortalPermissionKeys.AUDIT_ACTION_CORRECTION_REVIEWED, actor,
                PortalPermissionKeys.AUDIT_TARGET_TYPE_CORRECTION, String.valueOf(requestId),
                "Profile correction withdrawn. Status=Closed");
        return PortalServiceResult.ok(Boolean.TRUE);
    }

    private void auditDenied(String actorName, String targetId, String... requiredKeys)
    {
        auditService.recordAccessDenied(actorName, targetId, PortalPermissionKeys.denialSummary(
                "Profile correction denied", requiredKeys));
    }

    private static String currentValue(EmployeeProfileSnapshot snapshot, String fieldName)
    {
        if (EmployeeProfileFieldWhitelist.DISPLAY_NAME.equals(fieldName))
        {
            return snapshot.getDisplayName();
        }
        if (EmployeeProfileFieldWhitelist.PREFERRED_NAME.equals(fieldName))
        {
            return snapshot.getPreferredName();
        }
        if (EmployeeProfileFieldWhitelist.WORK_EMAIL.equals(fieldName))
        {
            return snapshot.getWorkEmail();
        }
        return snapshot.getOrganizationDisplayName();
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
