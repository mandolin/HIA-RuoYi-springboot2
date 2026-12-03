package com.ruoyi.portal.service.impl;

import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.portal.constant.PortalPermissionKeys;
import com.ruoyi.portal.domain.PortalOperationAudit;
import com.ruoyi.portal.mapper.PortalOperationAuditMapper;
import com.ruoyi.portal.service.IPortalOperationAuditService;

/**
 * <lang>
 *   <zh-CN>V5 审计写入实现。文本按列宽截断、空值给低敏回退；写失败留诊断并返回假，不中断主业务。</zh-CN>
 *   <en>V5 audit writer. Text is truncated to column widths, blanks get low-sensitivity fallbacks; write failures are logged and return false.</en>
 * </lang>
 *
 * @author ruoyi
 */
@Service
public class PortalOperationAuditServiceImpl implements IPortalOperationAuditService
{
    private static final Logger log = LoggerFactory.getLogger(PortalOperationAuditServiceImpl.class);

    @Autowired
    private PortalOperationAuditMapper auditMapper;

    @Override
    public boolean recordSuccess(String action, String actorName, String targetType, String targetId, String summary)
    {
        return record(action, PortalPermissionKeys.AUDIT_OUTCOME_SUCCESS, actorName, targetType, targetId, summary);
    }

    @Override
    public boolean recordAccessDenied(String actorName, String targetId, String summary)
    {
        return record(PortalPermissionKeys.AUDIT_ACTION_ACCESS_DENIED, PortalPermissionKeys.AUDIT_OUTCOME_FAILURE,
                actorName, PortalPermissionKeys.AUDIT_TARGET_TYPE_REQUEST, targetId, summary);
    }

    private boolean record(String action, String outcome, String actorName, String targetType, String targetId, String summary)
    {
        PortalOperationAudit audit = new PortalOperationAudit();
        audit.setOccurredUtc(new Date());
        audit.setCategory(normalize(PortalPermissionKeys.AUDIT_CATEGORY_BUSINESS_MODULE, 80, "General"));
        audit.setAction(normalize(action, 80, "Update"));
        audit.setOutcome(normalize(outcome, 20, PortalPermissionKeys.AUDIT_OUTCOME_SUCCESS));
        audit.setActorUserName(normalize(actorName, 100, "(anonymous)"));
        audit.setTargetType(normalize(targetType, 80, "Unknown"));
        audit.setTargetId(normalize(targetId, 200, ""));
        audit.setSummary(normalize(summary, 500, ""));
        try
        {
            return auditMapper.insertAudit(audit) == 1;
        }
        catch (Exception ex)
        {
            log.warn("V5 audit write failed: category={}, action={}", audit.getCategory(), audit.getAction(), ex);
            return false;
        }
    }

    private static String normalize(String value, int maxLength, String fallback)
    {
        if (value == null)
        {
            return fallback;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty())
        {
            return fallback;
        }
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}
