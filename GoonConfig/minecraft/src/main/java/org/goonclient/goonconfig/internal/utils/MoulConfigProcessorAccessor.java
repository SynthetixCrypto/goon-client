package org.goonclient.goonconfig.internal.utils;

//? if moul_compat {
import io.github.notenoughupdates.moulconfig.Config;
import org.goonclient.goonconfig.relocator.annotations.MoulConfig;

@MoulConfig
public interface MoulConfigProcessorAccessor<T extends Config> {

    T goonconfig$getConfig();

}
//? }