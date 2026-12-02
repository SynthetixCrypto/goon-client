package org.goonclient.numericalenchantments;

import net.fabricmc.api.ModInitializer;

import org.goonclient.numericalenchantments.config.NumericalEnchantmentsConfig;

public class NumericalEnchantments
    implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static NumericalEnchantmentsConfig config;

    @Override
    public void onInitialize(
    ) {
        config = new NumericalEnchantmentsConfig();
    }
}
