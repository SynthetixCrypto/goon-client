package org.goonclient.numericalenchantments.mixins;

import net.minecraft.client.gui.screen.game.inventory.PlayerInventoryScreen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import org.goonclient.numericalenchantments.NumericalEnchantments;
import org.goonclient.numericalenchantments.RomanNumerals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerInventoryScreen.class)
public class InventoryEffectRendererMixin {

    @Unique
    private int numericalEnchantments$potionAmplifierLevel;

    @Redirect(
        method = "drawStatusEffects",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/effect/StatusEffectInstance;getAmplifier()I", ordinal = 0)
    )
    private int numericalEnchantments$skipOriginalCode(StatusEffectInstance instance) {
        if (NumericalEnchantments.config.betterRomanNumerals) {
            this.numericalEnchantments$potionAmplifierLevel = instance.getAmplifier();
            return 1;
        }
        return instance.getAmplifier();
    }

    @Redirect(
        method = "drawStatusEffects",
        at =
        @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resource/language/I18n;translate(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;",
            ordinal = 1)
    )
    private String numericalEnchantments$addRomanNumeral(String translateKey, Object[] parameters) {
        if (NumericalEnchantments.config.betterRomanNumerals) {
            if (this.numericalEnchantments$potionAmplifierLevel > 0) {
                return RomanNumerals.toRoman(this.numericalEnchantments$potionAmplifierLevel + 1);
            }
            return "";
        }
        return I18n.translate(translateKey, parameters);
    }

}
