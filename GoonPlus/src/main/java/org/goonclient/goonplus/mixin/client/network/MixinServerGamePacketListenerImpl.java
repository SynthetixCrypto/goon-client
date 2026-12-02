package org.goonclient.goonplus.mixin.client.network;

//? if > 1.8.9 {
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.goonclient.goonplus.client.host.P2PPeerAlerts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListenerImpl {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "onDisconnect", at = @At("HEAD"))
    private void goonplus$alertHostOnTimeout(DisconnectionDetails details, CallbackInfo ci) {
        P2PPeerAlerts.onPlayerDisconnected(
            ((ServerCommonPacketListenerAccessor) this).getGoonplusConnection().getRemoteAddress(),
            player.getName().getString(),
            details.reason()
        );
    }
}
//?} else {
/*import net.minecraft.network.Connection;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.text.Text;
import org.goonclient.goonplus.client.host.P2PPeerAlerts;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class MixinServerGamePacketListenerImpl {
    @Shadow
    public ServerPlayerEntity player;

    @Shadow
    @Final
    public Connection connection;

    @Inject(method = "onDisconnect", at = @At("HEAD"))
    private void goonplus$alertHostOnTimeout(Text reason, CallbackInfo ci) {
        P2PPeerAlerts.onPlayerDisconnected(this.connection.getAddress(), this.player.getName(), reason);
    }
}
*///?}
