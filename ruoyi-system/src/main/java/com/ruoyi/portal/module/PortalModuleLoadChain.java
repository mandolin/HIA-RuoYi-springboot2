package com.ruoyi.portal.module;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * <lang>
 *   <zh-CN>服务端装载决策链：清单校验 → 依赖解析 → 档位放行 → 包状态 → 入口解析。
 *   单模块失败只记低敏诊断并跳过，不抛异常、不终止整批；只做决策，不解析包、不写界面、不写审计行。</zh-CN>
 *   <en>Server-side load decision chain: manifest validation → dependency resolution → profile gating → package state → entry resolution.
 *   A failing module only yields a low-sensitivity diagnostic and is skipped; no exception escapes and the batch continues. Decision only: no package parsing, no UI write, no audit row.</en>
 * </lang>
 *
 * @author ruoyi
 */
public final class PortalModuleLoadChain
{
    private PortalModuleLoadChain()
    {
    }

    /**
     * <lang>
     *   <zh-CN>按依赖拓扑顺序返回可装载模块；重复包标识整组不可信，任一校验失败的模块跳过并记录诊断。</zh-CN>
     *   <en>Returns loadable modules in dependency-topological order; duplicate package IDs make the whole group untrusted, and any module failing a check is skipped with a diagnostic.</en>
     * </lang>
     *
     * @param candidates 装载候选
     * @param allowlist Profile 允许集
     * @param profile 活动档位
     * @return 装载结果（放行、跳过与诊断）
     */
    public static PortalLoadOutcome load(List<PortalLoadCandidate> candidates,
            PortalProfileAllowlist allowlist, String profile)
    {
        List<String> admitted = new ArrayList<String>();
        List<String> skipped = new ArrayList<String>();
        List<String> diagnostics = new ArrayList<String>();

        if (candidates == null || candidates.isEmpty())
        {
            return new PortalLoadOutcome(admitted, skipped, diagnostics);
        }

        Set<String> duplicates = duplicatePackages(candidates);
        Map<String, PortalLoadCandidate> eligible = new HashMap<String, PortalLoadCandidate>();
        for (PortalLoadCandidate candidate : candidates)
        {
            if (candidate == null || candidate.getManifest() == null)
            {
                continue;
            }
            String packageId = candidate.getManifest().getPackageId();
            if (packageId == null || duplicates.contains(packageId))
            {
                skipped.add(packageId == null ? "<unknown>" : packageId);
                diagnostics.add(diagnostic(packageId, "DuplicatePackage"));
                continue;
            }
            if (!passesChecks(candidate, allowlist, profile, packageId, skipped, diagnostics))
            {
                continue;
            }
            eligible.put(packageId, candidate);
        }

        List<String> ordered = topologicalOrder(eligible, skipped, diagnostics);
        admitted.addAll(ordered);
        return new PortalLoadOutcome(admitted, skipped, diagnostics);
    }

    private static boolean passesChecks(PortalLoadCandidate candidate, PortalProfileAllowlist allowlist,
            String profile, String packageId, List<String> skipped, List<String> diagnostics)
    {
        if (!PortalModuleManifestValidator.validate(candidate.getManifest()).isSuccess())
        {
            skipped.add(packageId);
            diagnostics.add(diagnostic(packageId, "ManifestInvalid"));
            return false;
        }
        if (!PortalLoadCandidate.PACKAGE_ENABLED.equals(candidate.getPackageState()))
        {
            skipped.add(packageId);
            diagnostics.add(diagnostic(packageId, "PackageDisabled"));
            return false;
        }
        String moduleKind = candidate.getManifest().getModuleKind() == null
                ? PortalModuleManifestValidator.MODULE_KIND_CORE : candidate.getManifest().getModuleKind();
        if (allowlist == null || !allowlist.isAllowed(profile, packageId, moduleKind))
        {
            skipped.add(packageId);
            diagnostics.add(diagnostic(packageId, "ProfileNotAllowed"));
            return false;
        }
        if (!PortalEntrySource.resolve(candidate.getManifest(), allowlist, profile).isSuccess())
        {
            skipped.add(packageId);
            diagnostics.add(diagnostic(packageId, "EntryUnresolved"));
            return false;
        }
        return true;
    }

    private static List<String> topologicalOrder(Map<String, PortalLoadCandidate> eligible,
            List<String> skipped, List<String> diagnostics)
    {
        Map<String, Integer> indegree = new HashMap<String, Integer>();
        Map<String, List<String>> dependents = new HashMap<String, List<String>>();
        for (String packageId : eligible.keySet())
        {
            indegree.put(packageId, 0);
            dependents.put(packageId, new ArrayList<String>());
        }
        Set<String> unresolved = new HashSet<String>();
        for (PortalLoadCandidate candidate : eligible.values())
        {
            String packageId = candidate.getManifest().getPackageId();
            for (String dependency : candidate.getDependencies())
            {
                if (!eligible.containsKey(dependency))
                {
                    indegree.put(packageId, indegree.get(packageId) + 1);
                    unresolved.add(packageId);
                    continue;
                }
                dependents.get(dependency).add(packageId);
                indegree.put(packageId, indegree.get(packageId) + 1);
            }
        }
        for (String packageId : unresolved)
        {
            skipped.add(packageId);
            diagnostics.add(diagnostic(packageId, "DependencyUnresolved"));
        }

        Queue<String> ready = new LinkedList<String>();
        for (Map.Entry<String, Integer> entry : indegree.entrySet())
        {
            if (entry.getValue() == 0)
            {
                ready.add(entry.getKey());
            }
        }
        List<String> ordered = new ArrayList<String>();
        while (!ready.isEmpty())
        {
            String current = ready.poll();
            ordered.add(current);
            for (String dependent : dependents.get(current))
            {
                int remaining = indegree.get(dependent) - 1;
                indegree.put(dependent, remaining);
                if (remaining == 0)
                {
                    ready.add(dependent);
                }
            }
        }

        Set<String> skippedSet = new HashSet<String>(skipped);
        Set<String> orderedSet = new HashSet<String>(ordered);
        for (Map.Entry<String, Integer> entry : indegree.entrySet())
        {
            String packageId = entry.getKey();
            if (entry.getValue() > 0 && !skippedSet.contains(packageId) && !orderedSet.contains(packageId))
            {
                skipped.add(packageId);
                diagnostics.add(diagnostic(packageId, "DependencyCycle"));
            }
        }
        return ordered;
    }

    private static Set<String> duplicatePackages(List<PortalLoadCandidate> candidates)
    {
        Set<String> seen = new HashSet<String>();
        Set<String> duplicates = new HashSet<String>();
        for (PortalLoadCandidate candidate : candidates)
        {
            if (candidate == null || candidate.getManifest() == null)
            {
                continue;
            }
            String packageId = candidate.getManifest().getPackageId();
            if (packageId == null)
            {
                continue;
            }
            if (!seen.add(packageId))
            {
                duplicates.add(packageId);
            }
        }
        return duplicates;
    }

    private static String diagnostic(String packageId, String category)
    {
        return "Package=" + (packageId == null ? "<unknown>" : packageId) + ", Category=" + category;
    }
}
