package org.goonclient.goondebug.mods;

import org.goonclient.goondebug.util.Log;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class DependencyResolver {

    private final Map<String, ModJar> byId = new HashMap<>();
    private final Map<String, String> providerOf = new HashMap<>();

    public DependencyResolver(Collection<ModJar> mods) {
        for (ModJar mod : mods) {
            byId.put(mod.id(), mod);
        }
        for (ModJar mod : mods) {
            for (String provided : mod.providedIds()) {
                String existing = providerOf.get(provided);
                if (existing == null) {
                    providerOf.put(provided, mod.id());
                } else if (!existing.equals(mod.id()) && provided.equals(mod.id())) {
                    providerOf.put(provided, mod.id());
                }
            }
        }
    }

    public ModJar get(String modId) {
        return byId.get(modId);
    }

    public Set<String> allModIds() {
        return new TreeSet<>(byId.keySet());
    }

    public Set<String> resolve(Collection<String> targets, Set<String> available) {
        Set<String> effective = new LinkedHashSet<>();
        Deque<String> queue = new ArrayDeque<>();

        for (String target : targets) {
            if (available.contains(target) && effective.add(target)) {
                queue.add(target);
            }
        }

        while (!queue.isEmpty()) {
            ModJar mod = byId.get(queue.poll());
            if (mod == null) {
                continue;
            }
            for (String dependency : mod.dependencies()) {
                String provider = providerOf.get(dependency);
                if (provider == null) {
                    continue;
                }
                if (available.contains(provider) && effective.add(provider)) {
                    queue.add(provider);
                }
            }
        }
        return effective;
    }

    public Map<String, List<String>> unsatisfiedDependencies(Set<String> available) {
        Map<String, List<String>> out = new HashMap<>();
        for (String modId : available) {
            ModJar mod = byId.get(modId);
            if (mod == null) {
                continue;
            }
            List<String> missing = new ArrayList<>();
            for (String dependency : mod.dependencies()) {
                String provider = providerOf.get(dependency);
                if (provider == null || !available.contains(provider)) {
                    missing.add(dependency);
                }
            }
            if (!missing.isEmpty()) {
                out.put(modId, missing);
            }
        }
        return out;
    }

    public void logSummary() {
        int withDeps = 0;
        for (ModJar mod : byId.values()) {
            if (!mod.dependencies().isEmpty()) {
                withDeps++;
            }
        }
        Log.debug("dependency graph: " + byId.size() + " jars, " + providerOf.size()
                + " provided ids, " + withDeps + " jars declaring requirements");
    }
}
