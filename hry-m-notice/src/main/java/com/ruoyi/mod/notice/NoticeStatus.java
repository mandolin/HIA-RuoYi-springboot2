package com.ruoyi.mod.notice;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * <lang>
 *   <zh-CN>公告通知状态白名单：Draft/Published/Archived；发布与归档由应用层守卫，不写数据库 CHECK。</zh-CN>
 *   <en>Status whitelist for announcements: Draft/Published/Archived; publish and archive are guarded in the application layer, not by database CHECK.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class NoticeStatus
{
    public static final String DRAFT = "Draft";
    public static final String PUBLISHED = "Published";
    public static final String ARCHIVED = "Archived";

    private static final Set<String> ALL = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(
            DRAFT, PUBLISHED, ARCHIVED)));

    private NoticeStatus()
    {
    }

    /**
     * <lang>
     *   <zh-CN>状态是否在白名单内；按 Ordinal 精确匹配。</zh-CN>
     *   <en>Whether a status is in the whitelist, using ordinal exact match.</en>
     * </lang>
     *
     * @param status 状态
     * @return 是否允许
     */
    public static boolean isAllowed(String status)
    {
        return status != null && ALL.contains(status);
    }

    /**
     * <lang>
     *   <zh-CN>起点到终点是否为已登记迁移：Draft→Published→Archived。</zh-CN>
     *   <en>Whether a from-to pair is a registered transition: Draft→Published→Archived.</en>
     * </lang>
     *
     * @param from 起点状态
     * @param to 终点状态
     * @return 是否允许迁移
     */
    public static boolean canTransition(String from, String to)
    {
        return DRAFT.equals(from) && PUBLISHED.equals(to)
                || PUBLISHED.equals(from) && ARCHIVED.equals(to);
    }
}
