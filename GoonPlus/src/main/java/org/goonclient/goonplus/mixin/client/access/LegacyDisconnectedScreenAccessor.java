package org.goonclient.goonplus.mixin.client.access;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.multiplayer.DisconnectedScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DisconnectedScreen.class)
public interface LegacyDisconnectedScreenAccessor {
    @Accessor("parent")
    Screen goonplusParent();

    @Accessor("title")
    String goonplusTitle();

    @Accessor("reason")
    Text goonplusReason();
}
*///?}
