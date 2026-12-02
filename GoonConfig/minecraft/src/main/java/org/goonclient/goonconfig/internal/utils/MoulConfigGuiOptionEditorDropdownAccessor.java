package org.goonclient.goonconfig.internal.utils;

//? if moul_compat {
import org.goonclient.goonconfig.relocator.annotations.MoulConfig;

@MoulConfig
public interface MoulConfigGuiOptionEditorDropdownAccessor {

    String[] goonconfig$values();

    boolean goonconfig$useOrdinal();

    Enum<?>[] goonconfig$constants();

}
//? }
