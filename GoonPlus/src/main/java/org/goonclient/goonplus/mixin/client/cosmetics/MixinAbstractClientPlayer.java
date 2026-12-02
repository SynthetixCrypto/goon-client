package org.goonclient.goonplus.mixin.client.cosmetics;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import org.goonclient.goonplus.client.cosmetics.CosmeticEquipment;
import org.goonclient.goonplus.client.cosmetics.PlayerSkinCache;
import org.goonclient.goonplus.client.cosmetics.access.PlayerCosmeticsAccess;
import org.goonclient.goonplus.client.cosmetics.access.PlayerEmotesAccess;
import org.goonclient.goonplus.client.emotes.playback.EmoteController;
import org.goonclient.goonplus.compat.LinkedModOutfits;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

//? if >= 1.21.10 {
import net.minecraft.world.entity.player.PlayerSkin;
//?}

//? if < 1.21.10 {
/*import net.minecraft.client.resources.PlayerSkin;
*///?}

@Mixin(value = AbstractClientPlayer.class, priority = 1500)
public abstract class MixinAbstractClientPlayer implements PlayerEmotesAccess, PlayerCosmeticsAccess {
    @Shadow
    private PlayerInfo playerInfo;

    @Unique
    private EmoteController goonplus$emoteController;

    @Unique
    private CosmeticEquipment goonplus$cosmeticEquipment;

    @Unique
    private final PlayerSkinCache goonplus$skinCache = new PlayerSkinCache();

    @Override
    public EmoteController goonplus$emoteController() {
        EmoteController controller = goonplus$emoteController;
        if (controller == null) {
            controller = new EmoteController();
            goonplus$emoteController = controller;
        }
        return controller;
    }

    @Override
    public CosmeticEquipment goonplus$cosmeticEquipment() {
        CosmeticEquipment equipment = goonplus$cosmeticEquipment;
        if (equipment == null) {
            equipment = new CosmeticEquipment();
            goonplus$cosmeticEquipment = equipment;
        }
        return equipment;
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void goonplus$tickEmote(CallbackInfo ci) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        goonplus$emoteController().tick(self);
        LinkedModOutfits.tick(self, self.getUUID(), self.tickCount);
    }

    @ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin goonplus$replaceCapeTexture(PlayerSkin original) {
        if (this.playerInfo == null) {
            return original;
        }

        GameProfile profile = this.playerInfo.getProfile();
        //~ if >= 1.21.10 'getId' -> 'id'
        UUID player = profile.id();
        return goonplus$skinCache.apply(player, profile, original);
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.world.World;
import org.goonclient.goonplus.client.GoonPlusConfig;
import org.goonclient.goonplus.client.cosmetics.CapeResolver;
import org.goonclient.goonplus.client.cosmetics.CosmeticAssetCache;
import org.goonclient.goonplus.client.cosmetics.CosmeticEquipment;
import org.goonclient.goonplus.client.cosmetics.LocalSkinOverride;
import org.goonclient.goonplus.client.cosmetics.MojangCapeService;
import org.goonclient.goonplus.client.cosmetics.MojangSkinService;
import org.goonclient.goonplus.client.cosmetics.access.PlayerCosmeticsAccess;
import org.goonclient.goonplus.client.cosmetics.access.PlayerEmotesAccess;
import org.goonclient.goonplus.client.emotes.playback.EmoteController;
import org.goonclient.goonplus.client.gui.preview.PreviewSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(value = ClientPlayerEntity.class, priority = 1500)
public abstract class MixinAbstractClientPlayer extends PlayerEntity implements PlayerEmotesAccess, PlayerCosmeticsAccess {
    @Unique
    private EmoteController goonplus$emoteController;

    @Unique
    private CosmeticEquipment goonplus$cosmeticEquipment;

    private MixinAbstractClientPlayer(World world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    protected abstract PlayerInfo getInfo();

    @Override
    public EmoteController goonplus$emoteController() {
        EmoteController controller = goonplus$emoteController;
        if (controller == null) {
            controller = new EmoteController();
            goonplus$emoteController = controller;
        }
        return controller;
    }

    @Override
    public CosmeticEquipment goonplus$cosmeticEquipment() {
        CosmeticEquipment equipment = goonplus$cosmeticEquipment;
        if (equipment == null) {
            equipment = new CosmeticEquipment();
            goonplus$cosmeticEquipment = equipment;
        }
        return equipment;
    }

    @Override
    public void tick() {
        super.tick();
        goonplus$emoteController().tick((ClientPlayerEntity) (Object) this);
    }

    @ModifyReturnValue(method = "getCapeTextureLocation", at = @At("RETURN"))
    private Identifier goonplus$replaceCapeTexture(Identifier original) {
        UUID playerId = ((ClientPlayerEntity) (Object) this).getUuid();
        switch (CapeResolver.decide(playerId, original == null ? null : original.getNamespace())) {
            case GOONPLUS:
                return goonplus$orOriginal(CosmeticAssetCache.getCapeTexture(playerId), original);
            case MOJANG:
                return goonplus$orOriginal(MojangCapeService.localCapeTexture(), original);
            case VANILLA:
                PlayerInfo info = getInfo();
                return info == null ? null : info.getCapeTexture();
            case NONE:
                return null;
            default:
                return original;
        }
    }

    @ModifyReturnValue(method = "getSkinTextureLocation()Lnet/minecraft/resource/Identifier;", at = @At("RETURN"))
    private Identifier goonplus$replaceSkinTexture(Identifier original) {
        PreviewSkin skin = goonplus$localSkin();
        return skin != null ? skin.getTexture() : original;
    }

    @ModifyReturnValue(method = "getModelType", at = @At("RETURN"))
    private String goonplus$replaceSkinModel(String original) {
        PreviewSkin skin = goonplus$localSkin();
        if (skin == null) return original;
        return skin.getSlim() ? "slim" : "default";
    }

    @Unique
    private PreviewSkin goonplus$localSkin() {
        UUID playerId = ((ClientPlayerEntity) (Object) this).getUuid();
        PreviewSkin skin = LocalSkinOverride.forPlayer(playerId);
        if (skin == null) return null;
        PlayerInfo info = getInfo();
        return info == null || MojangSkinService.isStaleLocalSkin(playerId, info.getSkinTexture().toString()) ? skin : null;
    }

    @Unique
    private static Identifier goonplus$orOriginal(Identifier cape, Identifier original) {
        return cape != null ? cape : original;
    }

    @Inject(method = "getFovModifier", at = @At("HEAD"), cancellable = true)
    private void goonplus$disableDynamicFov(CallbackInfoReturnable<Float> cir) {
        if (!GoonPlusConfig.getDynamicFov()) cir.setReturnValue(1.0F);
    }
}
*///?}
