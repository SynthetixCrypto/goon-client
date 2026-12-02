package org.goonclient.goonplus.mixin.compat.sodium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if >= 26.2 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.systems.RenderSystem;
//? if >= 26.3 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.oit.OitStage;
//?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
*///?}
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.minecraft.resources.Identifier;
import org.goonclient.goonplus.client.lobby.LobbySodiumUniforms;
import org.goonclient.goonplus.client.lobby.LobbySodiumWave;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer", remap = false)
public abstract class MixinShaderChunkRendererPipelineLobby {
    //? if >= 26.2 {
    //? if >= 26.3 {
    @Unique
    private static final String goonplus$BUILDER = "Lcom/mojang/renderpearl/api/pipeline/RenderPipeline$Builder;";
    @Unique
    private static final String goonplus$PIPELINE = "Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;";
    @Unique
    private static final String goonplus$SNIPPETS = "[Lcom/mojang/renderpearl/api/pipeline/RenderPipeline$Snippet;";
    //?} else {
    /*@Unique
    private static final String goonplus$BUILDER = "Lcom/mojang/blaze3d/pipeline/RenderPipeline$Builder;";
    @Unique
    private static final String goonplus$PIPELINE = "Lcom/mojang/blaze3d/pipeline/RenderPipeline;";
    @Unique
    private static final String goonplus$SNIPPETS = "[Lcom/mojang/blaze3d/pipeline/RenderPipeline$Snippet;";
    *///?}
    @Unique
    private static final String goonplus$IDENTIFIER = "Lnet/minecraft/resources/Identifier;";
    @Unique
    private static final String goonplus$SHADER = "blocks/block_layer_opaque";
    @Unique
    private static final String goonplus$PASS = "Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/TerrainRenderPass;";
    @Unique
    private static final String goonplus$OIT_STAGE = "Lnet/minecraft/client/renderer/oit/OitStage;";
    @Unique
    private static final String goonplus$CREATE = "createShader(Ljava/lang/String;" + goonplus$PASS + ")" + goonplus$PIPELINE;
    @Unique
    private static final String goonplus$CREATE_OIT = "createOITShader(Ljava/lang/String;" + goonplus$PASS + goonplus$OIT_STAGE + ")Lnet/minecraft/client/renderer/oit/OitPipelineSet;";

    @Unique
    private static final Map<TerrainRenderPass, RenderPipeline> goonplus$programs = new HashMap<>();
    //? if >= 26.3
    @Unique private static final Map<TerrainRenderPass, OitPipelineSet> goonplus$oitPrograms = new HashMap<>();
    @Unique
    private static boolean goonplus$building;

    //? if >= 26.3 {
    @Inject(method = "compileProgram(" + goonplus$PASS + goonplus$OIT_STAGE + ")" + goonplus$PIPELINE, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void goonplus$lobbyProgram(TerrainRenderPass pass, OitStage stage, CallbackInfoReturnable<RenderPipeline> cir) {
        if (!LobbySodiumWave.active()) return;
        RenderPipeline program = LobbySodiumUniforms.ready() ? this.goonplus$program(pass, stage) : null;
        LobbySodiumUniforms.bound = program != null;
        if (program != null) cir.setReturnValue(program);
    }
    //?} else {
    /*@Inject(method = "compileProgram(" + goonplus$PASS + ")" + goonplus$PIPELINE, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void goonplus$lobbyProgram(TerrainRenderPass pass, CallbackInfoReturnable<RenderPipeline> cir) {
        if (!LobbySodiumWave.active()) return;
        RenderPipeline program = LobbySodiumUniforms.ready() ? this.goonplus$program(pass) : null;
        LobbySodiumUniforms.bound = program != null;
        if (program != null) cir.setReturnValue(program);
    }
    *///?}

    //? if >= 26.3 {
    @Unique
    private RenderPipeline goonplus$program(TerrainRenderPass pass, OitStage stage) {
        try {
            RenderPipeline program;
            if (stage == null) {
                program = goonplus$programs.get(pass);
                if (program == null) {
                    program = (RenderPipeline) this.goonplus$build("createShader", new Class<?>[]{String.class, TerrainRenderPass.class}, goonplus$SHADER, pass);
                    goonplus$programs.put(pass, program);
                    LobbySodiumUniforms.built(program.getLocation());
                }
            } else {
                OitPipelineSet set = goonplus$oitPrograms.get(pass);
                if (set == null) {
                    set = (OitPipelineSet) this.goonplus$build("createOITShader", new Class<?>[]{String.class, TerrainRenderPass.class, OitStage.class}, goonplus$SHADER, pass, stage);
                    goonplus$oitPrograms.put(pass, set);
                    LobbySodiumUniforms.built(set.accumulatePipeline().getLocation());
                }
                program = set.getPipeline(stage);
            }
            if (RenderSystem.getCompiledPipelineNullable(program) != null) return program;
            LobbySodiumWave.fail("Sodium lobby pipeline " + program.getLocation() + " did not compile", null);
        } catch (Throwable error) {
            LobbySodiumWave.fail("Sodium lobby pipeline", error);
        }
        return null;
    }
    //?} else {
    /*@Unique
    private RenderPipeline goonplus$program(TerrainRenderPass pass) {
        try {
            RenderPipeline program = goonplus$programs.get(pass);
            if (program == null) {
                program = (RenderPipeline) this.goonplus$build("createShader", new Class<?>[]{String.class, TerrainRenderPass.class}, goonplus$SHADER, pass);
                goonplus$programs.put(pass, program);
                LobbySodiumUniforms.built(program.getLocation());
            }
            if (RenderSystem.getDevice().precompilePipeline(program).isValid()) return program;
            LobbySodiumWave.fail("Sodium lobby pipeline " + program.getLocation() + " did not compile", null);
        } catch (Throwable error) {
            LobbySodiumWave.fail("Sodium lobby pipeline", error);
        }
        return null;
    }
    *///?}

    @Unique
    private Object goonplus$build(String name, Class<?>[] types, Object... args) throws Throwable {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle handle = lookup.unreflect(lookup.lookupClass().getDeclaredMethod(name, types)).bindTo(this);
        goonplus$building = true;
        try {
            return handle.invokeWithArguments(args);
        } finally {
            goonplus$building = false;
        }
    }

    @ModifyExpressionValue(
            method = {goonplus$CREATE, goonplus$CREATE_OIT},
            at = @At(value = "INVOKE", target = goonplus$PIPELINE + "builder(" + goonplus$SNIPPETS + ")" + goonplus$BUILDER),
            remap = false,
            require = 0
    )
    private RenderPipeline.Builder goonplus$waveGroup(RenderPipeline.Builder builder) {
        return goonplus$building ? builder.withBindGroupLayout(LobbySodiumUniforms.LAYOUT) : builder;
    }

    @ModifyArg(
            method = {goonplus$CREATE, goonplus$CREATE_OIT},
            at = @At(value = "INVOKE", target = goonplus$BUILDER + "withLocation(" + goonplus$IDENTIFIER + ")" + goonplus$BUILDER),
            remap = false,
            require = 0
    )
    private Identifier goonplus$location(Identifier id) {
        return goonplus$building ? LobbySodiumUniforms.lobbyPipelineId(id) : id;
    }

    @ModifyArg(
            method = {goonplus$CREATE, goonplus$CREATE_OIT},
            at = @At(value = "INVOKE", target = goonplus$BUILDER + "withVertexShader(" + goonplus$IDENTIFIER + ")" + goonplus$BUILDER),
            remap = false,
            require = 0
    )
    private Identifier goonplus$vertex(Identifier id) {
        return goonplus$building ? LobbySodiumUniforms.lobbyId(id) : id;
    }

    @ModifyArg(
            method = {goonplus$CREATE, goonplus$CREATE_OIT},
            at = @At(value = "INVOKE", target = goonplus$BUILDER + "withFragmentShader(" + goonplus$IDENTIFIER + ")" + goonplus$BUILDER),
            remap = false,
            require = 0
    )
    private Identifier goonplus$fragment(Identifier id) {
        return goonplus$building ? LobbySodiumUniforms.lobbyId(id) : id;
    }

    //? if >= 26.3 {
    @ModifyArg(
            method = goonplus$CREATE_OIT,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/oit/OitPipelineSet;builder(Ljava/lang/String;" + goonplus$BUILDER + ")Lnet/minecraft/client/renderer/oit/OitPipelineSet$Builder;"
            ),
            index = 0,
            remap = false,
            require = 0
    )
    private String goonplus$oitSuffix(String suffix) {
        return goonplus$building ? LobbySodiumUniforms.lobbySuffix(suffix) : suffix;
    }
    //?}
    //?}
}
