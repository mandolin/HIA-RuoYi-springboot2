package com.ruoyi.portal.service;

import java.util.Set;
import com.ruoyi.portal.domain.EmployeeProfileSnapshot;
import com.ruoyi.portal.domain.PortalServiceResult;

/**
 * <lang>
 *   <zh-CN>员工资料只读确认服务：只读当前绑定资料，确认记录追加式，不改主数据。</zh-CN>
 *   <en>Read-only profile confirmation service: reads the active binding, appends confirmations and never mutates master data.</en>
 * </lang>
 *
 * @author ruoyi
 */
public interface IEmployeeProfileConfirmationService
{
    /**
     * <lang>
     *   <zh-CN>读取当前 Active 绑定下的低敏资料，越权写 AccessDenied 审计。</zh-CN>
     *   <en>Reads the low-sensitivity profile under the active binding; access denials are audited.</en>
     * </lang>
     *
     * @param userId 用户编号
     * @param actorName 操作者展示名
     * @param permissionKeys 调用方持有的权限键
     * @return 资料快照或低敏失败结果
     */
    PortalServiceResult<EmployeeProfileSnapshot> loadCurrentProfile(Long userId, String actorName, Set<String> permissionKeys);

    /**
     * <lang>
     *   <zh-CN>追加一条确认记录，只写低敏快照，不改员工与绑定。</zh-CN>
     *   <en>Appends one confirmation record with a low-sensitivity snapshot, leaving employee and binding untouched.</en>
     * </lang>
     *
     * @param userId 用户编号
     * @param actorName 操作者展示名
     * @param permissionKeys 调用方持有的权限键
     * @return 确认记录编号或低敏失败结果
     */
    PortalServiceResult<Long> confirmProfile(Long userId, String actorName, Set<String> permissionKeys);
}
