package com.ruoyi.portal.domain;

import java.util.Date;

/**
 * <lang>
 *   <zh-CN>资料只读确认记录，追加式写入，不更新员工主数据。</zh-CN>
 *   <en>Append-only read-only profile confirmation record; employee master data is untouched.</en>
 * </lang>
 *
 * @author ruoyi
 */
public class EmployeeProfileConfirmation
{
    private Long confirmationId;
    private Long employeeId;
    private Long userId;
    private Long bindingId;
    private Date confirmedUtc;
    private String confirmedBy;
    private String snapshotEmployeeCode;
    private String snapshotDisplayName;
    private String snapshotPreferredName;
    private String snapshotWorkEmail;
    private String snapshotOrganizationDisplayName;

    public Long getConfirmationId()
    {
        return confirmationId;
    }

    public void setConfirmationId(Long confirmationId)
    {
        this.confirmationId = confirmationId;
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

    public Date getConfirmedUtc()
    {
        return confirmedUtc;
    }

    public void setConfirmedUtc(Date confirmedUtc)
    {
        this.confirmedUtc = confirmedUtc;
    }

    public String getConfirmedBy()
    {
        return confirmedBy;
    }

    public void setConfirmedBy(String confirmedBy)
    {
        this.confirmedBy = confirmedBy;
    }

    public String getSnapshotEmployeeCode()
    {
        return snapshotEmployeeCode;
    }

    public void setSnapshotEmployeeCode(String snapshotEmployeeCode)
    {
        this.snapshotEmployeeCode = snapshotEmployeeCode;
    }

    public String getSnapshotDisplayName()
    {
        return snapshotDisplayName;
    }

    public void setSnapshotDisplayName(String snapshotDisplayName)
    {
        this.snapshotDisplayName = snapshotDisplayName;
    }

    public String getSnapshotPreferredName()
    {
        return snapshotPreferredName;
    }

    public void setSnapshotPreferredName(String snapshotPreferredName)
    {
        this.snapshotPreferredName = snapshotPreferredName;
    }

    public String getSnapshotWorkEmail()
    {
        return snapshotWorkEmail;
    }

    public void setSnapshotWorkEmail(String snapshotWorkEmail)
    {
        this.snapshotWorkEmail = snapshotWorkEmail;
    }

    public String getSnapshotOrganizationDisplayName()
    {
        return snapshotOrganizationDisplayName;
    }

    public void setSnapshotOrganizationDisplayName(String snapshotOrganizationDisplayName)
    {
        this.snapshotOrganizationDisplayName = snapshotOrganizationDisplayName;
    }
}
