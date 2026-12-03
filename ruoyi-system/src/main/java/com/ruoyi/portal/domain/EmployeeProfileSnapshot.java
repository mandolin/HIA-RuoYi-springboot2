package com.ruoyi.portal.domain;

/**
 * <lang>
 *   <zh-CN>当前 Active 绑定下的低敏员工资料快照，只含展示所需字段。</zh-CN>
 *   <en>Low-sensitivity employee profile snapshot under the active binding.</en>
 * </lang>
 *
 * @author ruoyi
 */
public class EmployeeProfileSnapshot
{
    private Long employeeId;
    private Long bindingId;
    private String employeeCode;
    private String displayName;
    private String preferredName;
    private String workEmail;
    private String organizationDisplayName;

    public Long getEmployeeId()
    {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId)
    {
        this.employeeId = employeeId;
    }

    public Long getBindingId()
    {
        return bindingId;
    }

    public void setBindingId(Long bindingId)
    {
        this.bindingId = bindingId;
    }

    public String getEmployeeCode()
    {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode)
    {
        this.employeeCode = employeeCode;
    }

    public String getDisplayName()
    {
        return displayName;
    }

    public void setDisplayName(String displayName)
    {
        this.displayName = displayName;
    }

    public String getPreferredName()
    {
        return preferredName;
    }

    public void setPreferredName(String preferredName)
    {
        this.preferredName = preferredName;
    }

    public String getWorkEmail()
    {
        return workEmail;
    }

    public void setWorkEmail(String workEmail)
    {
        this.workEmail = workEmail;
    }

    public String getOrganizationDisplayName()
    {
        return organizationDisplayName;
    }

    public void setOrganizationDisplayName(String organizationDisplayName)
    {
        this.organizationDisplayName = organizationDisplayName;
    }
}
