package com.ruoyi.portal.mapper;

import com.ruoyi.portal.domain.PortalOperationAudit;

/**
 * <lang>
 *   <zh-CN>V5 统一运营审计写入口，只插不改不删。</zh-CN>
 *   <en>Write-only mapper for the V5 unified operation audit.</en>
 * </lang>
 *
 * @author ruoyi
 */
public interface PortalOperationAuditMapper
{
    /**
     * <lang>
     *   <zh-CN>插入一条低敏审计记录。</zh-CN>
     *   <en>Inserts one low-sensitivity audit record.</en>
     * </lang>
     *
     * @param audit 审计记录
     * @return 影响行数
     */
    int insertAudit(PortalOperationAudit audit);
}
