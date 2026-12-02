package org.goonclient.goonplus.mixin.client.access;

//? if > 1.8.9 {
import io.netty.channel.ChannelFuture;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ConnectScreen.class)
public interface ConnectionConnectScreenAccessor {
    @Accessor("parent")
    Screen goonplusParent();

    @Accessor("status")
    Component goonplusStatus();

    @Accessor("connection")
    Connection goonplusConnection();

    @Accessor("channelFuture")
    ChannelFuture goonplusChannelFuture();

    @Accessor("channelFuture")
    void goonplusSetChannelFuture(ChannelFuture future);

    @Accessor("aborted")
    void goonplusSetAborted(boolean aborted);
}
//?}
