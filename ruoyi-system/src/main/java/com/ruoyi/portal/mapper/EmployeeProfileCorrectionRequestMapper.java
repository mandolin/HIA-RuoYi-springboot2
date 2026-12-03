package com.ruoyi.portal.mapper;

import java.util.Date;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.portal.domain.EmployeeProfileCorrectionRequest;

/**
 * <lang>
 *   <zh-CN>员工资料更正申请数据层：提交、审核与本人撤回，均只改申请不改主数据。</zh-CN>
 *   <en>Data layer for correction requests: submit, review and self-cancel, never mutating employee master data.</en>
 * </lang>
 *
 * @author ruoyi
 */
public interface EmployeeProfileCorrectionRequestMapper
{
    int insertRequest(EmployeeProfileCorrectionRequest request);

    EmployeeProfileCorrectionRequest selectById(@Param("requestId") Long requestId);

    /**
     * <lang>
     *   <zh-CN>仅当申请仍为 Submitted 时写入审核结果。</zh-CN>
     *   <en>Writes the review result only while the request is still Submitted.</en>
     * </lang>
     *
     * @param request 带审核结果的申请
     * @return 影响行数
     */
    int reviewRequest(EmployeeProfileCorrectionRequest request);

    /**
     * <lang>
     *   <zh-CN>仅提交人本人且仍为 Submitted 时撤回为 Closed。</zh-CN>
     *   <en>Cancels to Closed only for the submitting user while the request is still Submitted.</en>
     * </lang>
     *
     * @param requestId 申请编号
     * @param userId 提交人编号
     * @param reviewedUtc 撤回时间
     * @param reviewedBy 撤回人
     * @param reviewNote 撤回说明
     * @return 影响行数
     */
    int cancelOwnRequest(@Param("requestId") Long requestId, @Param("userId") Long userId,
            @Param("reviewedUtc") Date reviewedUtc, @Param("reviewedBy") String reviewedBy,
            @Param("reviewNote") String reviewNote);
}
