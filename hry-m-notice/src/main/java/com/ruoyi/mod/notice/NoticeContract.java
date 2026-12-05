package com.ruoyi.mod.notice;

import com.ruoyi.portal.capability.ModuleCapabilityDeclaration;
import com.ruoyi.portal.constant.PortalPermissionKeys;

/**
 * <lang>
 *   <zh-CN>公告通知模块契约：只声明能力与所需权限键，不授权、不由模块自创能力或权限键。</zh-CN>
 *   <en>Contract of the announcement notice module: declares capability and required permission keys only; grants nothing and creates no capability or key.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class NoticeContract
{
    private NoticeContract()
    {
    }

    /**
     * <lang>
     *   <zh-CN>返回模块能力声明，供本体注册表校验；声明不授权。</zh-CN>
     *   <en>Returns the module capability declaration for registry validation; the declaration grants no permission.</en>
     * </lang>
     *
     * @return 能力声明
     */
    public static ModuleCapabilityDeclaration declaration()
    {
        return new ModuleCapabilityDeclaration(NoticeModule.PACKAGE_ID, NoticeModule.CAPABILITY_ID, "Independent");
    }

    /**
     * <lang>
     *   <zh-CN>发布公告所需权限键；不设管理员键。</zh-CN>
     *   <en>Permission key required to publish an announcement; no administrator key.</en>
     * </lang>
     *
     * @return 权限键
     */
    public static String publishKey()
    {
        return PortalPermissionKeys.ANNOUNCEMENT_PUBLISH;
    }

    /**
     * <lang>
     *   <zh-CN>查看公告所需权限键。</zh-CN>
     *   <en>Permission key required to view an announcement.</en>
     * </lang>
     *
     * @return 权限键
     */
    public static String viewKey()
    {
        return PortalPermissionKeys.ANNOUNCEMENT_VIEW;
    }

    /**
     * <lang>
     *   <zh-CN>标记已读所需权限键。</zh-CN>
     *   <en>Permission key required to mark an announcement as read.</en>
     * </lang>
     *
     * @return 权限键
     */
    public static String markReadKey()
    {
        return PortalPermissionKeys.ANNOUNCEMENT_MARK_READ;
    }
}
