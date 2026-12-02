package org.goonclient.goonplus.client.featured;

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;

public interface FeaturedServerListAccess {
    void goonplus$rebuildFeaturedServers();
    void goonplus$saveFeaturedServer(FeaturedServerRowRegistry.Row row, int moveDirection);
    void goonplus$moveSavedRow(ServerSelectionList.OnlineServerEntry moved, ServerData neighbor);
}
//?} else {
/*import java.util.List;

public interface FeaturedServerListAccess {
    void goonplus$rebuildFeaturedServers();
    void goonplus$saveFeaturedServer(FeaturedServerRowRegistry.Row row);
    List<String> goonplus$folders();
}
*///?}
