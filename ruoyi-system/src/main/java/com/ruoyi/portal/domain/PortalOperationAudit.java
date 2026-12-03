package com.ruoyi.portal.domain;

import java.util.Date;

/**
 * <lang>
 *   <zh-CN>V5 统一运营审计的写入对象，只承载低敏摘要，不采集请求正文、IP 或 UA。</zh-CN>
 *   <en>Write model for the V5 unified operation audit; carries low-sensitivity summaries only.</en>
 * </lang>
 *
 * @author ruoyi
 */
public class PortalOperationAudit
{
    private Date occurredUtc;
    private String category;
    private String action;
    private String outcome;
    private String actorUserName;
    private String targetType;
    private String targetId;
    private String summary;
    private String correlationId;

    public Date getOccurredUtc()
    {
        return occurredUtc;
    }

    public void setOccurredUtc(Date occurredUtc)
    {
        this.occurredUtc = occurredUtc;
    }

    public String getCategory()
    {
        return category;
    }

    public void setCategory(String category)
    {
        this.category = category;
    }

    public String getAction()
    {
        return action;
    }

    public void setAction(String action)
    {
        this.action = action;
    }

    public String getOutcome()
    {
        return outcome;
    }

    public void setOutcome(String outcome)
    {
        this.outcome = outcome;
    }

    public String getActorUserName()
    {
        return actorUserName;
    }

    public void setActorUserName(String actorUserName)
    {
        this.actorUserName = actorUserName;
    }

    public String getTargetType()
    {
        return targetType;
    }

    public void setTargetType(String targetType)
    {
        this.targetType = targetType;
    }

    public String getTargetId()
    {
        return targetId;
    }

    public void setTargetId(String targetId)
    {
        this.targetId = targetId;
    }

    public String getSummary()
    {
        return summary;
    }

    public void setSummary(String summary)
    {
        this.summary = summary;
    }

    public String getCorrelationId()
    {
        return correlationId;
    }

    public void setCorrelationId(String correlationId)
    {
        this.correlationId = correlationId;
    }
}
