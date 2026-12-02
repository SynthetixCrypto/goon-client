package org.goonclient.numericalenchantments.config;

import org.goonclient.numericalenchantments.NumericalEnchantments;
import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.annotations.Switch;

public class NumericalEnchantmentsConfig extends Config {
    public NumericalEnchantmentsConfig() {
        super(NumericalEnchantments.ID + ".json", NumericalEnchantments.NAME, Category.QOL);

        loadFrom("patcher.toml");
    }

    @Switch(
        title = "Numerical Enchantments",
        description = "Use readable numbers instead of Roman numerals on enchants."
    )
    public boolean numericalEnchants;

    @Switch(
        title = "Translate Unknown Roman Numerals",
        description = "Generate Roman numeral from enchantment and potion levels instead of using language file."
    )
    public boolean betterRomanNumerals = true;
}
