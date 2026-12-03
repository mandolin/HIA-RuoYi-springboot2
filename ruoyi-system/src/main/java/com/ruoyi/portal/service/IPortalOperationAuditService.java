package com.ruoyi.portal.service;

/**
 * <lang>
 *   <zh-CN>V5 统一运营审计服务：成功动作与越权拒绝都走这里，不新建第二套审计链。</zh-CN>
 *   <en>Unified V5 operation audit service for both successful actions and access denials.</en>
 * </lang>
 *
 * @author ruoyi
 */
public interface IPortalOperationAuditService
{
    /**
     * <lang>
     *   <zh-CN>写成功动作审计；写入失败留诊断并返回假，不中断主业务。</zh-CN>
     *   <en>Records a successful action; a write failure is logged and returns false without interrupting the main flow.</en>
     * </lang>
     *
     * @param action 动作键
     * @param actorName 操作者展示名
     * @param targetType 目标类型
     * @param targetId 目标标识
     * @param summary 低敏摘要
     * @return 是否写入成功
     */
    boolean recordSuccess(String action, String actorName, String targetType, String targetId, String summary);

    /**
     * <lang>
     *   <zh-CN>写越权拒绝审计，动作固定 AccessDenied、结果固定 Failure。</zh-CN>
     *   <en>Records an access denial with fixed AccessDenied action and Failure outcome.</en>
     * </lang>
     *
     * @param actorName 操作者展示名
     * @param targetId 目标标识
     * @param summary 只含权限键的低敏摘要
     * @return 是否写入成功
     */
    boolean recordAccessDenied(String actorName, String targetId, String summary);
}
