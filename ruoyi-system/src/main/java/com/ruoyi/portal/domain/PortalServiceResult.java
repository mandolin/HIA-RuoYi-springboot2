package com.ruoyi.portal.domain;

/**
 * <lang>
 *   <zh-CN>员工资料服务层的低敏结果对象，只携带成功标志、可展示说明与数据，不抛业务细节。</zh-CN>
 *   <en>Low-sensitivity service result carrying success flag, display-safe message and data.</en>
 * </lang>
 *
 * @param <T> 结果数据类型
 * @author ruoyi
 */
public class PortalServiceResult<T>
{
    private final boolean success;
    private final T data;
    private final String message;

    private PortalServiceResult(boolean success, T data, String message)
    {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    /**
     * <lang>
     *   <zh-CN>构造成功结果。</zh-CN>
     *   <en>Builds a successful result.</en>
     * </lang>
     *
     * @param data 数据
     * @param <T> 数据类型
     * @return 成功结果
     */
    public static <T> PortalServiceResult<T> ok(T data)
    {
        return new PortalServiceResult<T>(true, data, null);
    }

    /**
     * <lang>
     *   <zh-CN>构造失败结果，说明必须是可展示的低敏文本。</zh-CN>
     *   <en>Builds a failed result with a display-safe message.</en>
     * </lang>
     *
     * @param message 可展示说明
     * @param <T> 数据类型
     * @return 失败结果
     */
    public static <T> PortalServiceResult<T> fail(String message)
    {
        return new PortalServiceResult<T>(false, null, message);
    }

    public boolean isSuccess()
    {
        return success;
    }

    public T getData()
    {
        return data;
    }

    public String getMessage()
    {
        return message;
    }
}
