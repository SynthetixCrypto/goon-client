package org.goonclient.flashbacklegacy.shim.net.minecraft.server.packs.resources;

import org.goonclient.flashbacklegacy.shim.net.minecraft.resources.Identifier;

import java.util.Optional;

public interface ResourceManager extends ResourceProvider {
    ResourceManager CLASSPATH = id -> {
        String path = "assets/" + id.getNamespace() + "/" + id.getPath();
        return Optional.ofNullable(ResourceManager.class.getClassLoader().getResource(path)).map(Resource::new);
    };

    Optional<Resource> getResource(Identifier id);
}
