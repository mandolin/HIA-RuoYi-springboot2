package com.ruoyi.portal.service;

import java.util.Set;
import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>员工资料更正申请服务：四字段白名单、四状态迁移，只提交申请不改主数据。</zh-CN>
 *   <en>Correction request service with four-field whitelist and four statuses; requests only, no master data mutation.</en>
 * </lang>
 *
 * @author ruoyi
 */
public interface IEmployeeProfileCorrectionRequestService
{
    /**
     * <lang>
     *   <zh-CN>提交更正申请，当前值快照由服务端生成。</zh-CN>
     *   <en>Submits a correction request; the current-value snapshot is produced server-side.</en>
     * </lang>
     *
     * @param userId 用户编号
     * @param actorName 提交人展示名
     * @param permissionKeys 调用方持有的权限键
     * @param fieldName 白名单字段名
     * @param proposedValue 拟改值
     * @param note 申请说明，可空
     * @return 申请编号或低敏失败结果
     */
    PortalServiceResult<Long> submitRequest(Long userId, String actorName, Set<String> permissionKeys,
            String fieldName, String proposedValue, String note);

    /**
     * <lang>
     *   <zh-CN>审核申请，只允许 Reviewed/Closed/Rejected 为目标，且不回写主数据。</zh-CN>
     *   <en>Reviews a request with only Reviewed/Closed/Rejected targets; master data is never written back.</en>
     * </lang>
     *
     * @param requestId 申请编号
     * @param targetStatus 目标状态
     * @param reviewerName 审核人展示名
     * @param reviewNote 审核说明，可空
     * @param permissionKeys 调用方持有的权限键
     * @return 是否审核成功
     */
    PortalServiceResult<Boolean> reviewRequest(Long requestId, String targetStatus, String reviewerName,
            String reviewNote, Set<String> permissionKeys);

    /**
     * <lang>
     *   <zh-CN>提交人本人撤回仍为 Submitted 的申请，复用 Closed 状态。</zh-CN>
     *   <en>Lets the submitting user cancel a still-Submitted request, reusing the Closed status.</en>
     * </lang>
     *
     * @param requestId 申请编号
     * @param userId 提交人编号
     * @param actorName 操作者展示名
     * @param permissionKeys 调用方持有的权限键
     * @return 是否撤回成功
     */
    PortalServiceResult<Boolean> cancelOwnRequest(Long requestId, Long userId, String actorName, Set<String> permissionKeys);
}
