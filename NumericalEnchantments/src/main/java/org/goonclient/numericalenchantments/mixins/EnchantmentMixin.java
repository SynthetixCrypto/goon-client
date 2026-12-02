package org.goonclient.numericalenchantments.mixins;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.locale.I18n;
import org.goonclient.numericalenchantments.NumericalEnchantments;
import org.goonclient.numericalenchantments.RomanNumerals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {

    @Shadow
    public abstract String getTranslationKey();

    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void numericalEnchantments$modifyRomanNumerals(int level, CallbackInfoReturnable<String> cir) {
        String translation = I18n.translate(this.getTranslationKey()) + " ";
        if (NumericalEnchantments.config.numericalEnchants) {
            cir.setReturnValue(translation + level);
        } else if (NumericalEnchantments.config.betterRomanNumerals) {
            cir.setReturnValue(translation + RomanNumerals.toRoman(level));
        }
    }
}
