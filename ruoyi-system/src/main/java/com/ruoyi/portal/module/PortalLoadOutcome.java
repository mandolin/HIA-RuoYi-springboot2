package com.ruoyi.portal.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <lang>
 *   <zh-CN>装载结果：放行顺序、跳过清单与低敏诊断。单个模块失败只记诊断，不终止整批。</zh-CN>
 *   <en>Load outcome: admitted order, skipped packages and low-sensitivity diagnostics. A single module failure only records a diagnostic and never aborts the batch.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalLoadOutcome
{
    private final List<String> admitted;
    private final List<String> skipped;
    private final List<String> diagnostics;

    PortalLoadOutcome(List<String> admitted, List<String> skipped, List<String> diagnostics)
    {
        this.admitted = Collections.unmodifiableList(new ArrayList<String>(admitted));
        this.skipped = Collections.unmodifiableList(new ArrayList<String>(skipped));
        this.diagnostics = Collections.unmodifiableList(new ArrayList<String>(diagnostics));
    }

    public List<String> getAdmitted()
    {
        return admitted;
    }

    public List<String> getSkipped()
    {
        return skipped;
    }

    public List<String> getDiagnostics()
    {
        return diagnostics;
    }

    public boolean hasFailures()
    {
        return !skipped.isEmpty();
    }
}
