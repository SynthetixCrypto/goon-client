package org.goonclient.goonconfig.internal.mixin.compat.moulconfig;

//? if moul_compat {
import io.github.notenoughupdates.moulconfig.gui.editors.GuiOptionEditorDropdown;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import org.goonclient.goonconfig.internal.utils.MoulConfigGuiOptionEditorDropdownAccessor;
import org.goonclient.goonconfig.relocator.annotations.MoulConfig;
import org.goonclient.goonconfig.relocator.annotations.RelocatedMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@MoulConfig
@RelocatedMixin
@Mixin(value = GuiOptionEditorDropdown.class, remap = false)
public class Mixin_GuiOptionEditorDropdown implements MoulConfigGuiOptionEditorDropdownAccessor {
    @Shadow
    private boolean useOrdinal;
    @Shadow
    private Enum<?>[] constants;

    @Unique
    private String[] goonconfig$resolvedValues;

    // MoulConfig 3.x uses String[] for this field and 4.x uses List<StructuredText>
    // reflection avoids the @Shadow descriptor mismatch that breaks mixin application
    public String[] goonconfig$values() {
        if (goonconfig$resolvedValues != null) return goonconfig$resolvedValues;
        try {
            Field f = this.getClass().getDeclaredField("values");
            f.setAccessible(true);
            Object val = f.get(this);
            if (val instanceof String[]) {
                goonconfig$resolvedValues = (String[]) val;
            } else if (val instanceof List<?>) {
                List<?> list = (List<?>) val;
                String[] result = new String[list.size()];
                for (int i = 0; i < list.size(); i++) {
                    Object item = list.get(i);
                    if (item instanceof String) {
                        result[i] = (String) item;
                    } else {
                        try {
                            Method getText = item.getClass().getMethod("getText");
                            result[i] = (String) getText.invoke(item);
                        } catch (Exception e) {
                            result[i] = item.toString();
                        }
                    }
                }
                goonconfig$resolvedValues = result;
            } else {
                goonconfig$resolvedValues = new String[0];
            }
        } catch (Exception e) {
            goonconfig$resolvedValues = new String[0];
        }
        return goonconfig$resolvedValues;
    }

    public boolean goonconfig$useOrdinal() {
        return this.useOrdinal;
    }

    public Enum<?>[] goonconfig$constants() {
        return this.constants;
    }

}
//? }