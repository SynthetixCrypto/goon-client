package org.goonclient.goondebug.mods;

import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public final class Activator {

    private static final String DISABLED_SUFFIX = ".disabled";

    private final ModStateManager state;
    private final DependencyResolver resolver;

    public Activator(ModStateManager state, DependencyResolver resolver) {
        this.state = state;
        this.resolver = resolver;
    }

    public int activate(Collection<String> targetIds) throws IOException {
        Set<String> wanted = new HashSet<>(targetIds);
        int changed = 0;

        for (String modId : state.allModIds()) {
            ModJar mod = resolver.get(modId);
            if (mod == null) {
                continue;
            }
            boolean shouldBeEnabled = wanted.contains(modId);
            if (mod.enabled() == shouldBeEnabled && Files.exists(mod.path())) {
                continue;
            }
            if (setEnabled(mod, shouldBeEnabled)) {
                changed++;
            }
        }
        return changed;
    }

    public int enableAll() throws IOException {
        return activate(state.allModIds());
    }

    private boolean setEnabled(ModJar mod, boolean enable) throws IOException {
        Path current = mod.path();
        if (!Files.exists(current)) {
            Log.warn("mod jar disappeared: " + current.getFileName() + "; excluding " + mod.id());
            state.markMissing(mod.id());
            return false;
        }

        Path target = enable ? enabledPath(current) : disabledPath(current);
        if (target.equals(current)) {
            mod.setEnabled(enable);
            return false;
        }

        try {
            Files.move(current, target, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicUnsupported) {
            Files.move(current, target, StandardCopyOption.REPLACE_EXISTING);
        }
        mod.setPath(target);
        mod.setEnabled(enable);
        return true;
    }

    private static Path enabledPath(Path path) {
        String name = path.getFileName().toString();
        if (name.endsWith(DISABLED_SUFFIX)) {
            name = name.substring(0, name.length() - DISABLED_SUFFIX.length());
        }
        return path.resolveSibling(name);
    }

    private static Path disabledPath(Path path) {
        String name = path.getFileName().toString();
        if (!name.endsWith(DISABLED_SUFFIX)) {
            name = name + DISABLED_SUFFIX;
        }
        return path.resolveSibling(name);
    }
}
