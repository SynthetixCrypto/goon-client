package org.goonclient.goonconfig.internal.mixin.compat;

//? if modmenu_compat && > 1.8.9 {
import com.terraformersmc.modmenu.ModMenu;
import org.goonclient.goonconfig.internal.compat.ModMenuCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(ModMenu.class) 
public class Mixin_ModMenu {

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void init(CallbackInfo ci) {
        ModMenuCompat.enable();
    }

}
//? }