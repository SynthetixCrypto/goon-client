package org.goonclient.goonplus.mixin.client.cosmetics;

//? if > 1.8.9 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.goonclient.goonplus.client.lobby.LobbyAntics;
import org.goonclient.goonplus.client.lobby.LobbyHerobrine;
import org.goonclient.goonplus.client.lobby.LobbyHerobrineLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import org.goonclient.goonplus.client.cosmetics.render.CosmeticRenderLayer;
import org.goonclient.goonplus.client.emotes.effects.EmoteEffectRenderLayer;
import org.goonclient.goonplus.compat.EntityModelFeaturesCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 1.21.11 {
import net.minecraft.client.model.player.PlayerModel;
//?}

//? if >= 1.21.10 {
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.goonclient.goonplus.client.cosmetics.render.PreviewCapeLayer;
//?}

//? if >= 1.21.4 {
import org.goonclient.goonplus.client.cosmetics.access.AvatarEmoteRenderAccess;
import org.goonclient.goonplus.client.cosmetics.access.PlayerEmotesAccess;
import org.goonclient.goonplus.client.emotes.playback.EmoteController;
import org.goonclient.goonplus.client.gui.pausescreen.PauseAvatar;
import org.goonclient.goonplus.client.lobby.LobbyAvatar;
import org.goonclient.goonplus.compat.NotEnoughAnimationsCompat;
//?}

//? if >= 1.21.10 {
import org.goonclient.goonplus.client.gui.preview.PlayerPreviewRenderer;
//?}

//? if < 1.21.11 {
/*import net.minecraft.client.model.PlayerModel;
*///?}

//? if >= 1.21.4 && < 1.21.10 {
/*import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?}

//? if < 1.21.10 {
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
*///?}

//? if = 1.21.1 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.goonclient.goonplus.client.gui.pausescreen.PauseAvatar;
*///?}

//? if >= 1.21.10 {
@Mixin(AvatarRenderer.class)
//?} else {
/*@Mixin(PlayerRenderer.class)
*///?}
public class MixinAvatarRenderer {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void goonplus$addEffectLayer(EntityRendererProvider.Context context, boolean slimSteve, CallbackInfo ci) {
        EntityModelFeaturesCompat.register();
        LivingEntityRendererInvoker invoker = (LivingEntityRendererInvoker) this;

        //? if >= 1.21.10 {
        @SuppressWarnings("unchecked")
        RenderLayerParent<AvatarRenderState, PlayerModel> parent =
            (RenderLayerParent<AvatarRenderState, PlayerModel>) this;
        //?} elif >= 1.21.4 {
        /*@SuppressWarnings("unchecked")
        RenderLayerParent<PlayerRenderState, PlayerModel> parent =
            (RenderLayerParent<PlayerRenderState, PlayerModel>) this;
        *///?} else {
        /*@SuppressWarnings("unchecked")
        RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent =
            (RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>) this;
        *///?}

        invoker.goonplus$invokeAddLayer(new EmoteEffectRenderLayer(parent));
        invoker.goonplus$invokeAddLayer(new CosmeticRenderLayer(parent));
        invoker.goonplus$invokeAddLayer(new LobbyHerobrineLayer(parent));

        //? if >= 1.21.10 {
        if (FabricLoader.getInstance().isModLoaded("waveycapes")) {
            invoker.goonplus$layers().add(
                new PreviewCapeLayer(parent, context.getModelSet(), context.getEquipmentAssets()));
        }
        //?}
    }
//?}

    //? if >= 1.21.4 {
    //? if >= 1.21.10 {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
        at = @At("RETURN")
    )
    private void goonplus$bindEmoteState(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
    //?} else {
    /*@Inject(
        method = "extractRenderState(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;F)V",
        at = @At("RETURN")
    )
    private void goonplus$bindEmoteState(AbstractClientPlayer entity, PlayerRenderState state, float partialTicks, CallbackInfo ci) {
    *///?}
        PauseAvatar.apply(entity, state);
        //? if >= 1.21.10 {
        if (entity instanceof LobbyAvatar || PlayerPreviewRenderer.isPreviewEntity(entity)) {
        //?} else {
        /*if (entity instanceof LobbyAvatar) {
        *///?}
            NotEnoughAnimationsCompat.detach(state);
        }
        if (!(state instanceof AvatarEmoteRenderAccess renderAccess)) {
            return;
        }

        EmoteController controller = entity instanceof PlayerEmotesAccess playerAccess
            ? playerAccess.goonplus$emoteController()
            : null;

        if (controller != null) {
            renderAccess.goonplus$bindEmoteController(controller);
        }
    }
    //?}

    //? if >= 1.21.10 {
    @Inject(
        method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
        at = @At("HEAD")
    )
    private void goonplus$leanHerobrine(AvatarRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
        LobbyHerobrine.lean(state.id, poseStack);
        LobbyAntics.spin(state.id, poseStack);
    }
    //?} elif >= 1.21.4 {
    /*@Inject(
        method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
        at = @At("HEAD")
    )
    private void goonplus$leanHerobrine(PlayerRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
        LobbyHerobrine.lean(state.id, poseStack);
        LobbyAntics.spin(state.id, poseStack);
    }
    *///?} elif > 1.8.9 {
    /*@Inject(
        method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
        at = @At("HEAD")
    )
    private void goonplus$leanHerobrine(AbstractClientPlayer player, PoseStack poseStack, float bob, float bodyRot, float partialTick, float scale, CallbackInfo ci) {
        LobbyHerobrine.lean(player.getId(), poseStack);
        LobbyAntics.spin(player.getId(), poseStack);
    }

    @Inject(
        method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void goonplus$hidePauseAvatarName(AbstractClientPlayer player, Component name, PoseStack poseStack, MultiBufferSource buffers, int light, float partialTick, CallbackInfo ci) {
        if (PauseAvatar.hidesName(player)) ci.cancel();
    }
    *///?}
//? if > 1.8.9
}

//? if = 1.8.9 {
/*import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.PlayerRenderer;
import org.goonclient.goonplus.client.lobby.LobbyAntics;
import org.goonclient.goonplus.client.lobby.LobbyHerobrine;
import org.goonclient.goonplus.client.cosmetics.render.CosmeticRenderLayer;
import org.goonclient.goonplus.client.emotes.effects.EmoteEffectRenderLayer;
import org.goonclient.goonplus.client.emotes.playback.ModelPoseApplicator;
import org.goonclient.goonplus.client.lobby.LobbyHerobrineLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class MixinAvatarRenderer {
    @Inject(method = "<init>(Lnet/minecraft/client/render/entity/EntityRenderDispatcher;Z)V", at = @At("RETURN"))
    private void goonplus$addCosmeticLayer(EntityRenderDispatcher dispatcher, boolean thinArms, CallbackInfo ci) {
        LivingEntityRendererInvoker invoker = (LivingEntityRendererInvoker) this;
        invoker.goonplus$invokeAddLayer(new EmoteEffectRenderLayer((PlayerRenderer) (Object) this));
        invoker.goonplus$invokeAddLayer(new CosmeticRenderLayer((PlayerRenderer) (Object) this));
        invoker.goonplus$invokeAddLayer(new LobbyHerobrineLayer((PlayerRenderer) (Object) this));
    }

    @Inject(method = {"renderRightArm", "renderLeftArm"}, at = @At("HEAD"))
    private void goonplus$enterFirstPersonHand(CallbackInfo ci) {
        ModelPoseApplicator.firstPersonHand = true;
    }

    @Inject(method = {"renderRightArm", "renderLeftArm"}, at = @At("RETURN"))
    private void goonplus$exitFirstPersonHand(CallbackInfo ci) {
        ModelPoseApplicator.firstPersonHand = false;
    }

    @Inject(method = "applyRotation(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;FFF)V", at = @At("HEAD"))
    private void goonplus$leanHerobrine(ClientPlayerEntity player, float bob, float bodyYaw, float tickDelta, CallbackInfo ci) {
        LobbyHerobrine.lean(player.getNetworkId());
        LobbyAntics.spin(player.getNetworkId());
    }
}
*///?}
