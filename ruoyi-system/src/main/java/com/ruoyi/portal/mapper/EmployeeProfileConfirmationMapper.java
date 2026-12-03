package com.ruoyi.portal.mapper;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.portal.domain.EmployeeProfileConfirmation;
import com.ruoyi.portal.domain.EmployeeProfileSnapshot;

/**
 * <lang>
 *   <zh-CN>资料只读确认数据层：只读当前绑定资料，追加确认记录。</zh-CN>
 *   <en>Data layer for read-only profile confirmation: reads the active binding and appends confirmation records.</en>
 * </lang>
 *
 * @author ruoyi
 */
public interface EmployeeProfileConfirmationMapper
{
    /**
     * <lang>
     *   <zh-CN>读取当前 Active 绑定下的低敏员工资料，无绑定时返回空。</zh-CN>
     *   <en>Reads the low-sensitivity profile under the active binding, or null when absent.</en>
     * </lang>
     *
     * @param userId 用户编号
     * @return 资料快照
     */
    EmployeeProfileSnapshot selectCurrentProfile(@Param("userId") Long userId);

    /**
     * <lang>
     *   <zh-CN>追加一条确认记录，不更新员工或绑定。</zh-CN>
     *   <en>Appends a confirmation record without updating employee or binding.</en>
     * </lang>
     *
     * @param confirmation 确认记录
     * @return 影响行数
     */
    int insertConfirmation(EmployeeProfileConfirmation confirmation);
}
