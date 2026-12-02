package org.goonclient.goonplus.mixin.compat.argentum;

//? if = 1.8.9 {
/*import org.embeddedt.embeddium.impl.render.shader.ShaderLoader;
import org.goonclient.goonplus.client.lobby.LobbySodiumWave;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.embeddedt.embeddium.impl.render.shader.ShaderLoader", remap = false)
public class MixinCeleritasShaderLoaderLobby {
    @Unique
    private static final String GOONPLUS_LOBBY_PREFIX = "sodium:goonplus_lobby/";

    @Inject(method = "getShaderSource(Ljava/lang/String;)Ljava/lang/String;", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private static void goonplus$lobbySource(String name, CallbackInfoReturnable<String> cir) {
        if (!name.startsWith(GOONPLUS_LOBBY_PREFIX)) return;
        String source = ShaderLoader.getShaderSource("sodium:" + name.substring(GOONPLUS_LOBBY_PREFIX.length()));
        String patched = name.endsWith(".vsh")
                ? LobbySodiumWave.patchVertex(source, LobbySodiumWave.Flavour.CELERITAS)
                : LobbySodiumWave.patchFragment(source, LobbySodiumWave.Flavour.CELERITAS);
        cir.setReturnValue(patched != null ? patched : source);
    }
}
*///?}
