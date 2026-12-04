package com.ruoyi.mod.probe;

/**
 * <lang>
 *   <zh-CN>容纳机制探针模块入口：只返回包标识，不承载业务、不写界面、不产生授权。</zh-CN>
 *   <en>Entry point of the accommodation-mechanism probe module: returns only the package ID, with no business logic, UI or permission grant.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class ProbeModule
{
    public static final String PACKAGE_ID = "HIA.ModuleProbe";
    public static final String CAPABILITY_ID = "BasicBusiness.FormBuilder";

    private ProbeModule()
    {
    }

    /**
     * <lang>
     *   <zh-CN>返回探针包标识，供机制验证读取；不返回任何权限。</zh-CN>
     *   <en>Returns the probe package ID for mechanism verification; grants no permission.</en>
     * </lang>
     *
     * @return 包标识
     */
    public static String packageId()
    {
        return PACKAGE_ID;
    }

    /**
     * <lang>
     *   <zh-CN>返回探针声明的能力标识；声明不等于授权。</zh-CN>
     *   <en>Returns the capability ID declared by the probe; a declaration grants no permission.</en>
     * </lang>
     *
     * @return 能力标识
     */
    public static String capabilityId()
    {
        return CAPABILITY_ID;
    }
}
