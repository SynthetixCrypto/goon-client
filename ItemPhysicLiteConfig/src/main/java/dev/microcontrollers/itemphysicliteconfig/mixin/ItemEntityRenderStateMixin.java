package dev.microcontrollers.itemphysicliteconfig.mixin;

//? if >=1.21.4 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.microcontrollers.itemphysicliteconfig.config.TheConfig;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ItemEntityRenderState.class, priority = 1500)
public class ItemEntityRenderStateMixin {

    @WrapMethod(method = "extractPhysic")
    private void skipExtractWhenDisabled(ItemEntity entity, Operation<Void> original) {
        if (TheConfig.enabled) original.call(entity);
    }
}
//?}
