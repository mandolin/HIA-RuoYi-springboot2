package com.ruoyi.portal.domain;

import java.util.Date;

/**
 * <lang>
 *   <zh-CN>员工资料更正申请，只提交申请与审核状态，不直接改员工主数据。</zh-CN>
 *   <en>Employee profile correction request; stores request and review state only, never mutates employee master data.</en>
 * </lang>
 *
 * @author ruoyi
 */
public class EmployeeProfileCorrectionRequest
{
    private Long requestId;
    private Long employeeId;
    private Long userId;
    private Long bindingId;
    private Date submittedUtc;
    private String submittedBy;
    private String fieldName;
    private String currentValueSnapshot;
    private String proposedValue;
    private String requestNote;
    private String requestStatus;
    private Date reviewedUtc;
    private String reviewedBy;
    private String reviewNote;

    public Long getRequestId()
    {
        return requestId;
    }

    public void setRequestId(Long requestId)
    {
        this.requestId = requestId;
    }

    public Long getEmployeeId()
    {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId)
    {
        this.employeeId = employeeId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getBindingId()
    {
        return bindingId;
    }

    public void setBindingId(Long bindingId)
    {
        this.bindingId = bindingId;
    }

    public Date getSubmittedUtc()
    {
        return submittedUtc;
    }

    public void setSubmittedUtc(Date submittedUtc)
    {
        this.submittedUtc = submittedUtc;
    }

    public String getSubmittedBy()
    {
        return submittedBy;
    }

    public void setSubmittedBy(String submittedBy)
    {
        this.submittedBy = submittedBy;
    }

    public String getFieldName()
    {
        return fieldName;
    }

    public void setFieldName(String fieldName)
    {
        this.fieldName = fieldName;
    }

    public String getCurrentValueSnapshot()
    {
        return currentValueSnapshot;
    }

    public void setCurrentValueSnapshot(String currentValueSnapshot)
    {
        this.currentValueSnapshot = currentValueSnapshot;
    }

    public String getProposedValue()
    {
        return proposedValue;
    }

    public void setProposedValue(String proposedValue)
    {
        this.proposedValue = proposedValue;
    }

    public String getRequestNote()
    {
        return requestNote;
    }

    public void setRequestNote(String requestNote)
    {
        this.requestNote = requestNote;
    }

    public String getRequestStatus()
    {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus)
    {
        this.requestStatus = requestStatus;
    }

    public Date getReviewedUtc()
    {
        return reviewedUtc;
    }

    public void setReviewedUtc(Date reviewedUtc)
    {
        this.reviewedUtc = reviewedUtc;
    }

    public String getReviewedBy()
    {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy)
    {
        this.reviewedBy = reviewedBy;
    }

    public String getReviewNote()
    {
        return reviewNote;
    }

    public void setReviewNote(String reviewNote)
    {
        this.reviewNote = reviewNote;
    }
}
