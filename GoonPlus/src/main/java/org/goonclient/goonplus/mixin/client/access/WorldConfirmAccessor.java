package org.goonclient.goonplus.mixin.client.access;

//? if > 1.8.9 {
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ConfirmScreen.class)
public interface WorldConfirmAccessor {
    @Accessor("message")
    Component goonplusMessage();

    //? if >= 1.21.8 {
    @Accessor("yesButtonComponent")
    //?} else {
    /*@Accessor("yesButton")
    *///?}
    Component goonplusYes();

    //? if >= 1.21.8 {
    @Accessor("noButtonComponent")
    //?} else {
    /*@Accessor("noButton")
    *///?}
    Component goonplusNo();

    @Accessor("callback")
    BooleanConsumer goonplusCallback();
}
//?}
