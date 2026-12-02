package org.goonclient.goondebug.mods;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class ModStateManager {

    public static final class Status {
        public boolean forceEnabled;
        public boolean forceDisabled;
        public boolean problematic;
        public boolean missing;

        public boolean isSearchCandidate() {
            return !forceEnabled && !forceDisabled && !problematic && !missing;
        }

        public boolean isActivatable() {
            return !forceDisabled && !missing;
        }
    }

    private final DependencyResolver resolver;
    private final Map<String, Status> statuses = new LinkedHashMap<>();

    public ModStateManager(Collection<ModJar> mods, DependencyResolver resolver) {
        this.resolver = resolver;
        for (ModJar mod : mods) {
            statuses.put(mod.id(), new Status());
        }
    }

    public DependencyResolver resolver() {
        return resolver;
    }

    public Status status(String modId) {
        return statuses.computeIfAbsent(modId, id -> new Status());
    }

    public Set<String> allModIds() {
        return new TreeSet<>(statuses.keySet());
    }

    public Set<String> pinOn(String modId) {
        Set<String> pinned = new TreeSet<>();
        if (!statuses.containsKey(modId)) {
            return pinned;
        }
        Set<String> closure = resolver.resolve(List.of(modId), activatable());
        for (String id : closure) {
            Status status = status(id);
            if (!status.forceEnabled) {
                status.forceEnabled = true;
                pinned.add(id);
            }
        }
        return pinned;
    }

    public void markProblematic(Collection<String> modIds) {
        for (String id : modIds) {
            status(id).problematic = true;
        }
    }

    public void markMissing(String modId) {
        status(modId).missing = true;
    }

    public Set<String> searchCandidates() {
        Set<String> out = new TreeSet<>();
        statuses.forEach((id, status) -> {
            if (status.isSearchCandidate()) {
                out.add(id);
            }
        });
        return out;
    }

    public Set<String> activatable() {
        Set<String> out = new TreeSet<>();
        statuses.forEach((id, status) -> {
            if (status.isActivatable()) {
                out.add(id);
            }
        });
        return out;
    }

    public Set<String> pinned() {
        Set<String> out = new TreeSet<>();
        statuses.forEach((id, status) -> {
            if (status.forceEnabled && !status.missing) {
                out.add(id);
            }
        });
        return out;
    }

    public Set<String> problematic() {
        Set<String> out = new TreeSet<>();
        statuses.forEach((id, status) -> {
            if (status.problematic) {
                out.add(id);
            }
        });
        return out;
    }

    public Set<String> effectiveSet(Collection<String> requested) {
        return effectiveSet(requested, true);
    }

    public Set<String> effectiveSet(Collection<String> requested, boolean includePinned) {
        Set<String> available = activatable();
        Set<String> targets = new TreeSet<>(requested);
        if (includePinned) {
            targets.addAll(pinned());
        }
        targets.retainAll(available);

        Set<String> effective = resolver.resolve(targets, available);
        effective.removeIf(id -> !status(id).isActivatable());
        return effective;
    }
}
