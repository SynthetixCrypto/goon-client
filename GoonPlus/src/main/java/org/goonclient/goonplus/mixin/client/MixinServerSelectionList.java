package org.goonclient.goonplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import org.goonclient.goonplus.client.featured.FeaturedServer;
import org.goonclient.goonplus.client.featured.FeaturedServerListAccess;
import org.goonclient.goonplus.client.featured.FeaturedServerModelsKt;
import org.goonclient.goonplus.client.featured.FeaturedServerRowRegistry;
import org.goonclient.goonplus.client.featured.FeaturedServers;
import org.goonclient.goonplus.client.featured.ServerFolders;
import org.goonclient.goonplus.mixin.client.access.AbstractSelectionListAccessor;
import org.goonclient.goonplus.mixin.client.access.OnlineServerEntryInvoker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;

@Mixin(ServerSelectionList.class)
public abstract class MixinServerSelectionList implements FeaturedServerListAccess {
    private static final int GOONPLUS$SPONSORED_HEADER_HEIGHT = 18;

    @Shadow @Final private JoinMultiplayerScreen screen;
    @Shadow @Final private List<ServerSelectionList.OnlineServerEntry> onlineServers;
    @Shadow @Final private ServerSelectionList.Entry lanHeader;
    @Shadow @Final private List<ServerSelectionList.NetworkServerEntry> networkServers;

    @Inject(method = "refreshEntries", at = @At("HEAD"))
    private void goonplus$releaseFeaturedEntries(CallbackInfo ci) {
        FeaturedServerRowRegistry.release((ServerSelectionList) (Object) this);
    }

    @Inject(method = "refreshEntries", at = @At("RETURN"))
    private void goonplus$appendFeaturedEntries(CallbackInfo ci) {
        goonplus$rebuildFeaturedServers();
    }

    @Override
    public void goonplus$saveFeaturedServer(FeaturedServerRowRegistry.Row row, int moveDirection) {
        var servers = screen.getServers();
        var address = FeaturedServerModelsKt.normalizeServerAddress(row.data().ip);
        boolean alreadySaved = false;
        for (int index = 0; index < servers.size(); index++) {
            if (FeaturedServerModelsKt.normalizeServerAddress(servers.get(index).ip).equals(address)) {
                alreadySaved = true;
                break;
            }
        }

        if (!alreadySaved) {
            int previousSize = servers.size();
            servers.add(row.data(), false);
            int targetIndex = row.promoted() ? 0 : previousSize;
            if (moveDirection > 0 && targetIndex < previousSize) targetIndex++;
            if (moveDirection < 0 && targetIndex > 0) targetIndex--;
            for (int index = previousSize; index > targetIndex; index--) {
                servers.swap(index, index - 1);
            }
            servers.save();
        }

        var self = (ServerSelectionList) (Object) this;
        self.updateOnlineServers(servers);
        for (var entry : onlineServers) {
            if (FeaturedServerModelsKt.normalizeServerAddress(entry.getServerData().ip).equals(address)) {
                self.setSelected(entry);
                break;
            }
        }
    }

    @Override
    public void goonplus$moveSavedRow(ServerSelectionList.OnlineServerEntry moved, ServerData neighbor) {
        var self = (ServerSelectionList) (Object) this;
        var servers = screen.getServers();
        var position = new IdentityHashMap<ServerData, Integer>();
        for (int index = 0; index < servers.size(); index++) position.put(servers.get(index), index);
        onlineServers.sort(Comparator.comparingInt(entry -> position.getOrDefault(entry.getServerData(), Integer.MAX_VALUE)));

        //? if >= 1.21.10 {
        var children = mutableChildren();
        int from = children.indexOf(moved);
        int to = -1;
        for (int index = 0; index < children.size(); index++) {
            if (children.get(index) instanceof ServerSelectionList.OnlineServerEntry entry
                && entry.getServerData() == neighbor
                && FeaturedServerRowRegistry.get(entry) == null) {
                to = index;
                break;
            }
        }
        if (from >= 0 && to >= 0) {
            ((AbstractSelectionListAccessor) this).goonplus$swap(from, to);
            self.setSelected(moved);
            return;
        }
        //?}
        goonplus$rebuildFeaturedServers();
        if (mutableChildren().contains(moved)) self.setSelected(moved);
    }

    @Override
    public void goonplus$rebuildFeaturedServers() {
        var self = (ServerSelectionList) (Object) this;
        if (FeaturedServerRowRegistry.get(self.getSelected()) != null) self.setSelected(null);
        FeaturedServerRowRegistry.release(self);

        long now = System.currentTimeMillis();
        var snapshot = FeaturedServers.snapshot();
        var promoted = snapshot.featuredServers(now);
        var sponsored = snapshot.sponsoredServers(now);
        var savedByAddress = new HashMap<String, ServerData>();
        for (var entry : onlineServers) {
            savedByAddress.putIfAbsent(
                FeaturedServerModelsKt.normalizeServerAddress(entry.getServerData().ip),
                entry.getServerData()
            );
        }
        mutableChildren().clear();
        for (var server : promoted) {
            if (!savedByAddress.containsKey(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))) {
                addRemote(server, true);
            }
        }
        var groups = new ArrayList<>(ServerFolders.layout(
            onlineServers,
            entry -> entry.getServerData().ip,
            entry -> entry.getServerData().name
        ));
        groups.sort(Comparator.comparingInt(group -> group.folder == null ? 0 : 1));
        for (var group : groups) {
            if (group.folder != null) addFolderHeader(group.folder);
            if (group.folder == null || !ServerFolders.isCollapsed(group.folder)) {
                for (var entry : group.items) add(entry);
            }
        }
        add(lanHeader);
        for (var entry : networkServers) add(entry);

        boolean hasUnsavedSponsored = sponsored.stream().anyMatch(server ->
            !savedByAddress.containsKey(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))
        );
        if (hasUnsavedSponsored) {
            addHeader();
            for (var server : sponsored) {
                if (!savedByAddress.containsKey(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))) {
                    addRemote(server, false);
                }
            }
        }
        if (self.getSelected() != null && !mutableChildren().contains(self.getSelected())) self.setSelected(null);
    }

    private void addRemote(FeaturedServer server, boolean promoted) {
        var data = new ServerData(server.getName(), server.getAddress(), ServerData.Type.OTHER);
        var self = (ServerSelectionList) (Object) this;
        var entry = OnlineServerEntryInvoker.goonplus$create(self, screen, data);
        FeaturedServerRowRegistry.register(entry, self, screen, data, server, promoted, false);
        add(entry);
    }

    private void addFolderHeader(String folder) {
        var data = new ServerData(folder, "0.0.0.0", ServerData.Type.OTHER);
        var self = (ServerSelectionList) (Object) this;
        var entry = OnlineServerEntryInvoker.goonplus$create(self, screen, data);
        FeaturedServerRowRegistry.registerFolder(entry, self, screen, data, folder);
        add(entry, true);
    }

    private void addHeader() {
        var data = new ServerData("Sponsored", "0.0.0.0", ServerData.Type.OTHER);
        var self = (ServerSelectionList) (Object) this;
        var entry = OnlineServerEntryInvoker.goonplus$create(self, screen, data);
        FeaturedServerRowRegistry.register(entry, self, screen, data, null, false, true);
        add(entry, true);
    }

    private void add(ServerSelectionList.Entry entry) {
        add(entry, false);
    }

    private void add(ServerSelectionList.Entry entry, boolean sponsoredHeader) {
        var self = (ServerSelectionList) (Object) this;
        //? if >= 1.21.10 {
        entry.setX(self.getRowLeft());
        entry.setWidth(self.getRowWidth());
        entry.setY(self.getNextY());
        entry.setHeight(
            sponsoredHeader
                ? GOONPLUS$SPONSORED_HEADER_HEIGHT
                : ((AbstractSelectionListAccessor) this).goonplus$entryHeight()
        );
        //?}
        mutableChildren().add(entry);
    }

    @SuppressWarnings("unchecked")
    private List<ServerSelectionList.Entry> mutableChildren() {
        return (List<ServerSelectionList.Entry>) (List<?>) ((AbstractSelectionListAccessor) this).goonplus$children();
    }
}
//?} else {
/*import net.minecraft.client.gui.screen.menu.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.menu.multiplayer.MultiplayerServerListWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.LanServerEntry;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry;
import org.goonclient.goonplus.client.featured.FeaturedServer;
import org.goonclient.goonplus.client.featured.FeaturedServerListAccess;
import org.goonclient.goonplus.client.featured.FeaturedServerModelsKt;
import org.goonclient.goonplus.client.featured.FeaturedServerRowRegistry;
import org.goonclient.goonplus.client.featured.FeaturedServers;
import org.goonclient.goonplus.client.featured.ServerFolders;
import org.goonclient.goonplus.mixin.client.access.OnlineServerEntryInvoker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Mixin(MultiplayerServerListWidget.class)
public abstract class MixinServerSelectionList implements FeaturedServerListAccess {
    @Shadow @Final private MultiplayerScreen parent;
    @Shadow @Final private List<ServerListEntryWidget> servers;
    @Shadow @Final private List<LanServerEntry> lanServers;
    @Shadow @Final private EntryListWidget.Entry scanningWidget;
    @Shadow private int currentServerIndex;

    @Unique
    private final List<EntryListWidget.Entry> goonplus$display = new ArrayList<>();

    @Unique
    private final List<EntryListWidget.Entry> goonplus$featured = new ArrayList<>();

    @Unique
    private final List<String> goonplus$folders = new ArrayList<>();

    @Unique
    private Object goonplus$keptSelection;

    @Unique
    private boolean goonplus$keeping;

    @Inject(method = "setServers", at = @At("HEAD"))
    private void goonplus$rememberSelection(ServerList list, CallbackInfo ci) {
        goonplus$keptSelection = goonplus$keyOf(currentServerIndex);
        goonplus$keeping = true;
    }

    @Inject(method = "setServers", at = @At("RETURN"))
    private void goonplus$appendFeaturedEntries(ServerList list, CallbackInfo ci) {
        goonplus$rebuildFeaturedServers();
    }

    @Inject(method = "size", at = @At("HEAD"), cancellable = true)
    private void goonplus$countEntries(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(goonplus$count());
    }

    @Inject(method = "getEntry", at = @At("HEAD"), cancellable = true)
    private void goonplus$displayEntry(int index, CallbackInfoReturnable<EntryListWidget.Entry> cir) {
        cir.setReturnValue(goonplus$entryAt(index));
    }

    @Unique
    private int goonplus$count() {
        return goonplus$display.size() + 1 + lanServers.size() + goonplus$featured.size();
    }

    @Unique
    private EntryListWidget.Entry goonplus$entryAt(int index) {
        if (index < 0) return null;
        if (index < goonplus$display.size()) return goonplus$display.get(index);
        index -= goonplus$display.size();
        if (index == 0) return scanningWidget;
        index--;
        if (index < lanServers.size()) return lanServers.get(index);
        index -= lanServers.size();
        return index < goonplus$featured.size() ? goonplus$featured.get(index) : null;
    }

    @Unique
    private Object goonplus$keyOf(int index) {
        var entry = goonplus$entryAt(index);
        if (entry == null) return null;
        if (entry instanceof FeaturedServerRowRegistry.FolderHeader header) return "folder:" + header.folder();
        if (entry instanceof ServerListEntryWidget widget) {
            var row = FeaturedServerRowRegistry.get(widget);
            if (row == null) return widget.fetchServer();
            return (row.promoted() ? "promoted:" : "sponsored:") + FeaturedServerModelsKt.normalizeServerAddress(row.data().ip);
        }
        return index - goonplus$display.size();
    }

    @Unique
    private int goonplus$indexOf(Object key) {
        if (key == null) return -1;
        int count = goonplus$count();
        for (int index = 0; index < count; index++) {
            if (Objects.equals(key, goonplus$keyOf(index))) return index;
        }
        return -1;
    }

    @Override
    public List<String> goonplus$folders() {
        return goonplus$folders;
    }

    @Override
    public void goonplus$rebuildFeaturedServers() {
        var self = (MultiplayerServerListWidget) (Object) this;
        Object selection = goonplus$keeping ? goonplus$keptSelection : goonplus$keyOf(currentServerIndex);
        goonplus$keeping = false;
        goonplus$keptSelection = null;
        FeaturedServerRowRegistry.release(self);
        goonplus$display.clear();
        goonplus$featured.clear();
        goonplus$folders.clear();

        var groups = ServerFolders.layout(servers, entry -> entry.fetchServer().ip, entry -> Objects.toString(entry.fetchServer().name, ""));
        for (var group : groups) {
            if (group.folder != null) {
                goonplus$folders.add(group.folder);
                goonplus$display.add(new FeaturedServerRowRegistry.FolderHeader(self, parent, group.folder));
            }
            if (group.folder == null || !ServerFolders.isCollapsed(group.folder)) goonplus$display.addAll(group.items);
        }

        long now = System.currentTimeMillis();
        var snapshot = FeaturedServers.snapshot();
        var saved = new HashSet<String>();
        for (var entry : servers) saved.add(FeaturedServerModelsKt.normalizeServerAddress(entry.fetchServer().ip));

        for (var server : snapshot.featuredServers(now)) {
            if (!saved.contains(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))) {
                goonplus$addRemote(server, true);
            }
        }
        boolean headerAdded = false;
        for (var server : snapshot.sponsoredServers(now)) {
            if (saved.contains(FeaturedServerModelsKt.normalizeServerAddress(server.getAddress()))) continue;
            if (!headerAdded) {
                goonplus$featured.add(new FeaturedServerRowRegistry.Header());
                headerAdded = true;
            }
            goonplus$addRemote(server, false);
        }
        self.setCurrentServerIndex(goonplus$indexOf(selection));
    }

    @Unique
    private void goonplus$addRemote(FeaturedServer server, boolean promoted) {
        var data = new ServerListEntry(server.getName(), server.getAddress(), false);
        var entry = OnlineServerEntryInvoker.goonplus$create(parent, data);
        FeaturedServerRowRegistry.register(entry, (MultiplayerServerListWidget) (Object) this, parent, data, server, promoted);
        goonplus$featured.add(entry);
    }

    @Override
    public void goonplus$saveFeaturedServer(FeaturedServerRowRegistry.Row row) {
        ServerList list = parent.getServerList();
        var address = FeaturedServerModelsKt.normalizeServerAddress(row.data().ip);
        int index = -1;
        for (int i = 0; i < list.size(); i++) {
            if (FeaturedServerModelsKt.normalizeServerAddress(list.get(i).ip).equals(address)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            list.add(new ServerListEntry(row.data().name, row.data().ip, false));
            index = list.size() - 1;
            if (row.promoted()) {
                for (int i = index; i > 0; i--) list.swap(i, i - 1);
                index = 0;
            }
            list.save();
        }
        ((MultiplayerServerListWidget) (Object) this).setServers(list);
        var data = list.get(index);
        int shown = goonplus$indexOf(data);
        var folder = ServerFolders.folderOf(data.ip);
        if (shown < 0 && folder != null && ServerFolders.isCollapsed(folder)) {
            ServerFolders.toggle(folder);
            goonplus$rebuildFeaturedServers();
            shown = goonplus$indexOf(data);
        }
        parent.moveToServer(shown);
    }
}
*///?}
