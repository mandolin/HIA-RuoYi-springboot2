package com.ruoyi.mod.notice;

/**
 * <lang>
 *   <zh-CN>公告通知模块标识：只返回包标识与能力标识，不承载业务、不写界面、不产生授权。</zh-CN>
 *   <en>Identifiers of the announcement notice module: returns package and capability IDs only, with no business logic, UI or permission grant.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class NoticeModule
{
    public static final String PACKAGE_ID = "HIA.Notice";
    public static final String CAPABILITY_ID = "Foundation.Announcement";

    private NoticeModule()
    {
    }

    public static String packageId()
    {
        return PACKAGE_ID;
    }

    public static String capabilityId()
    {
        return CAPABILITY_ID;
    }
}
