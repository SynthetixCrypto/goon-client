package org.goonclient.goondebug.mods;

import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

public final class ModJar {

    private final String id;
    private final String name;
    private final String version;
    private Path path;

    private final Set<String> providedIds = new LinkedHashSet<>();

    private final Set<String> dependencies = new LinkedHashSet<>();

    private boolean enabled;

    public ModJar(String id, String name, String version, Path path, boolean enabled) {
        this.id = id;
        this.name = name == null || name.isBlank() ? id : name;
        this.version = version == null ? "" : version;
        this.path = path;
        this.enabled = enabled;
        this.providedIds.add(id);
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String version() {
        return version;
    }

    public Path path() {
        return path;
    }

    public boolean enabled() {
        return enabled;
    }

    void setEnabled(boolean value) {
        this.enabled = value;
    }

    void setPath(Path value) {
        this.path = value;
    }

    public Set<String> providedIds() {
        return providedIds;
    }

    public Set<String> dependencies() {
        return dependencies;
    }

    void addProvided(String providedId) {
        providedIds.add(providedId);
    }

    void addDependency(String dependencyId) {
        dependencies.add(dependencyId);
    }

    public String baseFileName() {
        String file = path.getFileName().toString();
        if (file.endsWith(".disabled")) {
            file = file.substring(0, file.length() - ".disabled".length());
        }
        if (file.endsWith(".jar")) {
            file = file.substring(0, file.length() - ".jar".length());
        }
        return file;
    }

    @Override
    public String toString() {
        return id + " (" + name + " " + version + ")";
    }
}
