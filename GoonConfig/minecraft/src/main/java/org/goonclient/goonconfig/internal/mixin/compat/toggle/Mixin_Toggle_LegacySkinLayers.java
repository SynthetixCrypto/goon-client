package org.goonclient.goonconfig.internal.mixin.compat.toggle;

import org.goonclient.goonconfig.api.toggle.v1.ModToggle;
import org.goonclient.goonconfig.api.ui.v1.ModToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.goonclient.skinlayers.skin.SkinMeshCache", remap = false)
public class Mixin_Toggle_LegacySkinLayers {
    @Unique
    private static final ModToggle goonconfig$toggle = ModToggles.handle("legacy-skin-layers");

    @Inject(method = {"forPlayer", "forSkull"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void goonconfig$noMesh(CallbackInfoReturnable<Object> cir) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(null);
    }
}
