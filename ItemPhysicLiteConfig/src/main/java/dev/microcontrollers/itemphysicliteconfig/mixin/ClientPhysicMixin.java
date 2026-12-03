package dev.microcontrollers.itemphysicliteconfig.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.microcontrollers.itemphysicliteconfig.config.TheConfig;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=1.21.4 {
import team.creative.itemphysiclite.ClientPhysic;
//?} else
//import team.creative.itemphysiclite.ItemPhysicLite;

//? if >=1.21.4 {
@Mixin(ClientPhysic.class)
//?} else
//@Mixin(ItemPhysicLite.class)
public class ClientPhysicMixin {
    //? if >=1.21.4 {
    @ModifyExpressionValue(method = "calculateRotation", at = @At(value = "FIELD", target = "Lteam/creative/itemphysiclite/ItemPhysicLiteConfig;rotateSpeed:F", opcode = Opcodes.GETFIELD))
            //?} else
    //@ModifyExpressionValue(method = "render", at = @At(value = "FIELD", target = "Lteam/creative/itemphysiclite/ItemPhysicLiteConfig;rotateSpeed:F", opcode = Opcodes.GETFIELD))
    private static float modifySpeed(float original) {
        return TheConfig.rotateSpeed;
    }
}
