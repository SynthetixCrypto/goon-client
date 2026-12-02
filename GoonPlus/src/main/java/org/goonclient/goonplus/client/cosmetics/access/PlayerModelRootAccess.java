package org.goonclient.goonplus.client.cosmetics.access;

//? if > 1.8.9 {
import net.minecraft.client.model.geom.ModelPart;

public interface PlayerModelRootAccess {
    ModelPart goonplus$root();
}
//?} else {
/*import net.minecraft.client.render.model.ModelPart;

public interface PlayerModelRootAccess {
    ModelPart goonplus$root();

    void goonplus$resetPart(ModelPart part);

    void goonplus$markPosed();
}
*///?}
