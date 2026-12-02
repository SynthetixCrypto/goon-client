package org.goonclient.goonzoom;

import java.util.Map;
import java.util.function.Consumer;

import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.Node;
import org.goonclient.goonconfig.api.config.v1.Properties;
import org.goonclient.goonconfig.api.config.v1.Property;
import org.goonclient.goonconfig.api.config.v1.Tree;
import org.goonclient.goonconfig.api.config.v1.annotations.Keybind;
import org.goonclient.goonconfig.api.platform.v1.Keys;
import org.goonclient.goonconfig.api.platform.v1.Platform;
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindHelper;
import org.goonclient.goonconfig.api.ui.v1.keybind.GoonConfigKeybind;

public class KeybindConfig extends Config {
	private static final int UNBOUND = -1;
	private static final Keys KEYS = Platform.compatibility().keys();

	@Keybind(title = "Zoom", subcategory = "Keybinds")
	public GoonConfigKeybind zoomKey = bind(KEYS.getKeyC(), down -> GoonZoom.instance().onZoomKey(down));

	@Keybind(title = "Secondary Zoom", subcategory = "Keybinds")
	public GoonConfigKeybind secondaryZoomKey = bind(KEYS.getKeyF6(), down -> GoonZoom.instance().onSecondaryZoomKey(down));

	@Keybind(title = "Zoom In", subcategory = "Keybinds")
	public GoonConfigKeybind zoomInKey = bind(UNBOUND, down -> { if (down) GoonZoom.instance().addScrollStep(1); });

	@Keybind(title = "Zoom Out", subcategory = "Keybinds")
	public GoonConfigKeybind zoomOutKey = bind(UNBOUND, down -> { if (down) GoonZoom.instance().addScrollStep(-1); });

	public KeybindConfig() {
		super("goonzoom-keybinds.json", "GoonZoom", Category.QOL);
	}

	@Override
	protected Tree makeTree() {
		Tree tree = super.makeTree();
		if (tree != null) tree.addMetadata("hidden", true);
		return tree;
	}

	// add a view of every keybind to another config's tree
	void addViews(Tree target) {
		if (tree == null) initialize(false);
		if (tree == null) return;
		for (Node node : tree.map.values()) {
			if (node instanceof Property) target.put(view(node.getID()));
		}
	}

	// void typed so the config doesn't save this view, reads/writes go to the real property
	@SuppressWarnings({"unchecked", "rawtypes"})
	private Property<?> view(String id) {
		Property<Object> real = real(id);
		Property<Object> view = Properties.functional(() -> real(id).get(), value -> {
			real(id).set(value);
			save();
		}, id, real.getTitle(), real.description, (Class) Void.class);
		Map<String, Object> metadata = real.getMetadata();
		if (metadata != null) view.addMetadata(metadata);
		view.addMetadata("oc_no_mc_mirror", true);
		return view;
	}

	private Property<Object> real(String id) {
		return Property.recast(getProperty(id));
	}

	private static GoonConfigKeybind bind(int key, Consumer<Boolean> action) {
		KeybindHelper builder = KeybindHelper.builder().action(action);
		if (key != UNBOUND) builder.key(key);
		return builder.build();
	}
}
