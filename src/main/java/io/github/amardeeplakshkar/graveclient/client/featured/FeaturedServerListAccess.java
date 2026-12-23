package io.github.amardeeplakshkar.graveclient.client.featured;

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;

public interface FeaturedServerListAccess {
    void graveclient$rebuildFeaturedServers();
    void graveclient$saveFeaturedServer(FeaturedServerRowRegistry.Row row, int moveDirection);
    void graveclient$moveSavedRow(ServerSelectionList.OnlineServerEntry moved, ServerData neighbor);
}
//?} else {
/*import java.util.List;

public interface FeaturedServerListAccess {
    void graveclient$rebuildFeaturedServers();
    void graveclient$saveFeaturedServer(FeaturedServerRowRegistry.Row row);
    List<String> graveclient$folders();
}
*///?}
