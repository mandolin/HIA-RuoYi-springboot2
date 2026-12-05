package com.ruoyi.mod.notice;

/**
 * <lang>
 *   <zh-CN>公告通知低敏数据模型：包标识、公告标识、标题、状态与发布来源；不写用户正文与凭据。</zh-CN>
 *   <en>Low-sensitivity data model for an announcement: package ID, notice ID, title, status and source; no user content or credentials.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class NoticeRecord
{
    private final String packageId;
    private final String noticeId;
    private final String title;
    private final String status;
    private final String source;

    public NoticeRecord(String packageId, String noticeId, String title, String status, String source)
    {
        this.packageId = packageId;
        this.noticeId = noticeId;
        this.title = title;
        this.status = status;
        this.source = source;
    }

    public String getPackageId()
    {
        return packageId;
    }

    public String getNoticeId()
    {
        return noticeId;
    }

    public String getTitle()
    {
        return title;
    }

    public String getStatus()
    {
        return status;
    }

    public String getSource()
    {
        return source;
    }

    /**
     * <lang>
     *   <zh-CN>状态是否在白名单内；只表达模型约束，不写库、不授权。</zh-CN>
     *   <en>Whether the status is in the whitelist; expresses a model constraint only, no persistence and no permission grant.</en>
     * </lang>
     *
     * @return 状态是否合法
     */
    public boolean hasAllowedStatus()
    {
        return NoticeStatus.isAllowed(status);
    }
}
